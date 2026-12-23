package com.ebookstore.dto;

import com.ebookstore.model.CartItem;
import java.util.List;

public class CartDto {
    private Long id;
    private Long userId;
    private List<CartItem> items;
    private Double totalPrice;

    public CartDto() {}

    public CartDto(Long userId, List<CartItem> items, Double totalPrice) {
        this.id = userId; // Use userId as cart ID for simplicity
        this.userId = userId;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
}
