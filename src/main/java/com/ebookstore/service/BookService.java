package com.ebookstore.service;

import com.ebookstore.dto.BookDetailDto;
import com.ebookstore.model.Book;
import com.ebookstore.model.Category;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Book> getBooks(Long categoryId, String author, String search) {
        if (search != null && !search.trim().isEmpty()) {
            return bookRepository.searchBooks(search.trim());
        } else if (categoryId != null) {
            List<Book> books = bookRepository.findByCategoryId(categoryId);
            if (author != null && !author.trim().isEmpty()) {
                String authorLower = author.trim().toLowerCase();
                return books.stream()
                        .filter(b -> b.getAuthor().toLowerCase().contains(authorLower))
                        .collect(Collectors.toList());
            }
            return books;
        } else if (author != null && !author.trim().isEmpty()) {
            return bookRepository.findByAuthorContainingIgnoreCase(author.trim());
        }
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + id));
    }

    public BookDetailDto getBookDetail(Long id) {
        Book book = getBookById(id);
        LocalDateTime tentativeDeliveryDate = LocalDateTime.now().plusDays(book.getTentativeDeliveryDays());
        List<Book> relatedBooks = getRelatedBooks(id);
        return new BookDetailDto(book, tentativeDeliveryDate, relatedBooks);
    }

    public List<Book> getRelatedBooks(Long bookId) {
        Book book = getBookById(bookId);
        List<Book> related = bookRepository.findRelatedBooks(book.getCategory().getId(), bookId);
        // limit to 5 elements
        return related.stream().limit(5).collect(Collectors.toList());
    }
}
