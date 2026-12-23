package com.ebookstore.controller;

import com.ebookstore.dto.CartDto;
import com.ebookstore.model.Order;
import com.ebookstore.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<?> getOrderHistory(@RequestParam Long userId) {
        try {
            List<Order> orders = orderService.getOrderHistory(userId);
            return ResponseEntity.ok(orders);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> checkout(@RequestBody Map<String, Object> body) {
        try {
            Long userId = ((Number) body.get("userId")).longValue();
            String shippingAddress = (String) body.get("shippingAddress");
            String paymentMethod = (String) body.get("paymentMethod");
            boolean redeemGiftPoints = (Boolean) body.get("redeemGiftPoints");

            Order order = orderService.checkout(userId, shippingAddress, paymentMethod, redeemGiftPoints);
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "userId, shippingAddress, paymentMethod, and redeemGiftPoints are required fields"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        try {
            Order order = orderService.cancelOrder(id);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/buy-again")
    public ResponseEntity<?> buyAgain(@PathVariable Long id) {
        try {
            CartDto cart = orderService.buyAgain(id);
            return ResponseEntity.ok(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}
