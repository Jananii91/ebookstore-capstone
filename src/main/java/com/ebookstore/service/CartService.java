package com.ebookstore.service;

import com.ebookstore.dto.CartDto;
import com.ebookstore.model.Book;
import com.ebookstore.model.CartItem;
import com.ebookstore.model.User;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.CartItemRepository;
import com.ebookstore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public CartService(CartItemRepository cartItemRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public CartDto getCart(Long userId) {
        // verify user exists
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        double totalPrice = items.stream()
                .mapToDouble(item -> item.getBook().getPrice() * item.getQuantity())
                .sum();
        return new CartDto(userId, items, Math.round(totalPrice * 100.0) / 100.0);
    }

    public CartDto addToCart(Long userId, Long bookId, int quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));

        if (book.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Sufficient stock not available. Available stock: " + book.getStockQuantity());
        }

        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndBookId(userId, bookId);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + quantity;
            if (book.getStockQuantity() < newQty) {
                throw new IllegalArgumentException("Sufficient stock not available for updated quantity. Available stock: " + book.getStockQuantity());
            }
            item.setQuantity(newQty);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem(user, book, quantity);
            cartItemRepository.save(newItem);
        }

        return getCart(userId);
    }

    public CartDto updateCartItem(Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found with ID: " + cartItemId));

        Book book = item.getBook();
        if (book.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Sufficient stock not available. Available stock: " + book.getStockQuantity());
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return getCart(item.getUser().getId());
    }

    public CartDto removeCartItem(Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found with ID: " + cartItemId));
        Long userId = item.getUser().getId();
        cartItemRepository.delete(item);
        return getCart(userId);
    }

    public void clearCart(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        cartItemRepository.deleteByUserId(userId);
    }
}
