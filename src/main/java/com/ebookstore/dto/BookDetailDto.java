package com.ebookstore.dto;

import com.ebookstore.model.Book;
import java.time.LocalDateTime;
import java.util.List;

public class BookDetailDto {
    private Book book;
    private LocalDateTime tentativeDeliveryDate;
    private List<Book> relatedBooks;

    public BookDetailDto() {}

    public BookDetailDto(Book book, LocalDateTime tentativeDeliveryDate, List<Book> relatedBooks) {
        this.book = book;
        this.tentativeDeliveryDate = tentativeDeliveryDate;
        this.relatedBooks = relatedBooks;
    }

    // Getters and Setters
    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public LocalDateTime getTentativeDeliveryDate() {
        return tentativeDeliveryDate;
    }

    public void setTentativeDeliveryDate(LocalDateTime tentativeDeliveryDate) {
        this.tentativeDeliveryDate = tentativeDeliveryDate;
    }

    public List<Book> getRelatedBooks() {
        return relatedBooks;
    }

    public void setRelatedBooks(List<Book> relatedBooks) {
        this.relatedBooks = relatedBooks;
    }
}
