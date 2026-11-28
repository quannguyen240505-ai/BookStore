package com.example.bookstore.dto;

public record BookView(String name, String isbn, String author, long price, int stock, String description) {
}
