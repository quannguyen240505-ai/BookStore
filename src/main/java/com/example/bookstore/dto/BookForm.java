package com.example.bookstore.dto;

public record BookForm(String name, String isbn, String author, long price, int stock, String description) {
}
