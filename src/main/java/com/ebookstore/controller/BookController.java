package com.ebookstore.controller;

import com.ebookstore.dto.BookDetailDto;
import com.ebookstore.model.Book;
import com.ebookstore.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<Book>> getBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(bookService.getBooks(categoryId, author, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        try {
            BookDetailDto bookDetail = bookService.getBookDetail(id);
            return ResponseEntity.ok(bookDetail);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/related")
    public ResponseEntity<?> getRelatedBooks(@PathVariable Long id) {
        try {
            List<Book> related = bookService.getRelatedBooks(id);
            return ResponseEntity.ok(related);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
