package com.ebookstore.model;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author; // represents the brand of the book

    @Column
    private String publisher;

    @Column(nullable = false)
    private Double price;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "cover_image_url")
    private String coverImageUrl;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "tentative_delivery_days", nullable = false)
    private Integer tentativeDeliveryDays = 3; // Default 3 days to deliver

    // Constructors
    public Book() {}

    public Book(String title, String author, String publisher, Double price, Integer stockQuantity, String coverImageUrl, Category category, Integer tentativeDeliveryDays) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.coverImageUrl = coverImageUrl;
        this.category = category;
        this.tentativeDeliveryDays = tentativeDeliveryDays;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Integer getTentativeDeliveryDays() {
        return tentativeDeliveryDays;
    }

    public void setTentativeDeliveryDays(Integer tentativeDeliveryDays) {
        this.tentativeDeliveryDays = tentativeDeliveryDays;
    }
}
