package com.ebookstore.service;

import com.ebookstore.dto.CartDto;
import com.ebookstore.model.*;
import com.ebookstore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PaymentRepository paymentRepository;
    private final CartService cartService;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository,
                        BookRepository bookRepository, PaymentRepository paymentRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.paymentRepository = paymentRepository;
        this.cartService = cartService;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrderHistory(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    public Order checkout(Long userId, String shippingAddress, String paymentMethod, boolean redeemGiftPoints) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        CartDto cart = cartService.getCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot checkout. The shopping cart is empty.");
        }

        // Verify stock for all items
        for (CartItem item : cart.getItems()) {
            if (item.getBook().getStockQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException("Sufficient stock not available for book: " + item.getBook().getTitle());
            }
        }

        double subtotal = cart.getTotalPrice();
        int pointsToRedeem = 0;
        double discountAmount = 0.0;

        if (redeemGiftPoints && user.getGiftPoints() > 0) {
            // Each gift point is worth $0.01. Cap the redemption to the subtotal amount.
            int maxPointsNeededForFree = (int) Math.ceil(subtotal * 100);
            pointsToRedeem = Math.min(user.getGiftPoints(), maxPointsNeededForFree);
            discountAmount = Math.round((pointsToRedeem * 0.01) * 100.0) / 100.0;
            if (discountAmount > subtotal) {
                discountAmount = subtotal;
            }
            user.setGiftPoints(user.getGiftPoints() - pointsToRedeem);
        }

        double totalAmount = Math.round((subtotal - discountAmount) * 100.0) / 100.0;

        // Calculate delivery date (max of book delivery days)
        int maxDeliveryDays = cart.getItems().stream()
                .mapToInt(item -> item.getBook().getTentativeDeliveryDays())
                .max()
                .orElse(3);
        LocalDateTime tentativeDeliveryDate = LocalDateTime.now().plusDays(maxDeliveryDays);

        Order order = new Order(user, shippingAddress, totalAmount, pointsToRedeem, discountAmount, paymentMethod, tentativeDeliveryDate);

        // Map cart items to order items and deduct stock
        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            book.setStockQuantity(book.getStockQuantity() - cartItem.getQuantity());
            bookRepository.save(book);

            OrderItem orderItem = new OrderItem(order, book, cartItem.getQuantity(), book.getPrice());
            order.addItem(orderItem);
        }

        // Earn new points: 10 gift points for every full $10 spent on totalAmount
        int earnedPoints = (int) (totalAmount / 10.0) * 10;
        user.setGiftPoints(user.getGiftPoints() + earnedPoints);
        userRepository.save(user);

        // Save Order (cascades save OrderItems)
        Order savedOrder = orderRepository.save(order);

        // Process payment record
        Payment payment = new Payment(savedOrder, totalAmount, paymentMethod, "COMPLETED");
        paymentRepository.save(payment);

        // Clear cart
        cartService.clearCart(userId);

        return savedOrder;
    }

    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        if ("CANCELLED".equals(order.getStatus())) {
            throw new IllegalArgumentException("Order has already been cancelled.");
        }

        // Verify cancellation window (48 hours)
        LocalDateTime orderDate = order.getOrderDate();
        if (orderDate.plusHours(48).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Order cancellation window has expired. Orders can only be cancelled within 48 hours of purchase.");
        }

        // Restore book stock
        for (OrderItem item : order.getItems()) {
            Book book = item.getBook();
            book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
            bookRepository.save(book);
        }

        // Restore gift points
        User user = order.getUser();
        int redeemedPoints = order.getGiftPointsRedeemed();
        // Also deduct points earned from this purchase
        int earnedPoints = (int) (order.getTotalAmount() / 10.0) * 10;

        int finalPoints = user.getGiftPoints() + redeemedPoints - earnedPoints;
        user.setGiftPoints(Math.max(0, finalPoints));
        userRepository.save(user);

        // Set order status
        order.setStatus("CANCELLED");
        orderRepository.save(order);

        // Update payment status
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getOrder().getId().equals(orderId))
                .findFirst()
                .orElse(null);
        if (payment != null) {
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
        }

        return order;
    }

    public CartDto buyAgain(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        Long userId = order.getUser().getId();
        for (OrderItem item : order.getItems()) {
            cartService.addToCart(userId, item.getBook().getId(), item.getQuantity());
        }

        return cartService.getCart(userId);
    }
}
