package com.ebookstore.service;

import com.ebookstore.model.Book;
import com.ebookstore.model.Order;
import com.ebookstore.model.OrderItem;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.OrderRepository;
import com.ebookstore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public RecommendationService(OrderRepository orderRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<Book> getRecommendations(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }

        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);

        if (orders.isEmpty()) {
            // No order history. Return the top 5 highest-stocked books as a general recommendation.
            return bookRepository.findAll().stream()
                    .filter(b -> b.getStockQuantity() > 0)
                    .sorted((b1, b2) -> b2.getStockQuantity().compareTo(b1.getStockQuantity()))
                    .limit(5)
                    .collect(Collectors.toList());
        }

        // Extract books already purchased
        Set<Long> purchasedBookIds = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .map(item -> item.getBook().getId())
                .collect(Collectors.toSet());

        // Extract categories of purchased books
        Set<Long> purchasedCategoryIds = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .map(item -> item.getBook().getCategory().getId())
                .collect(Collectors.toSet());

        // Recommend books in those categories that the user has NOT purchased yet, and have stock
        List<Book> recommended = new ArrayList<>();
        for (Long categoryId : purchasedCategoryIds) {
            List<Book> categoryBooks = bookRepository.findByCategoryId(categoryId);
            List<Book> unpurchased = categoryBooks.stream()
                    .filter(b -> b.getStockQuantity() > 0)
                    .filter(b -> !purchasedBookIds.contains(b.getId()))
                    .collect(Collectors.toList());
            recommended.addAll(unpurchased);
        }

        // If recommended is empty or short, fill it up with other in-stock books the user hasn't purchased
        if (recommended.size() < 5) {
            List<Book> otherBooks = bookRepository.findAll().stream()
                    .filter(b -> b.getStockQuantity() > 0)
                    .filter(b -> !purchasedBookIds.contains(b.getId()))
                    .filter(b -> !recommended.contains(b))
                    .limit(5 - recommended.size())
                    .collect(Collectors.toList());
            recommended.addAll(otherBooks);
        }

        // Limit to top 5 recommendations
        return recommended.stream().limit(5).collect(Collectors.toList());
    }
}
