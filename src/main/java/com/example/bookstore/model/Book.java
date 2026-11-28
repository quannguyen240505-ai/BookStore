package com.example.bookstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import javax.money.MonetaryAmount;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {
	@Column(unique = true, length = 20)
	private String isbn;
	private String author;
	@Column(length = 2000)
	private String description;

	protected Book() {
	}

	public Book(String name, MonetaryAmount price, String isbn, String author, String description) {
		super(name, price);
		this.isbn = isbn;
		this.author = author;
		this.description = description;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getAuthor() {
		return author;
	}

	public String getDescription() {
		return description;
	}

	public void updateDetails(String name, MonetaryAmount price, String author, String description) {
		setName(name);
		setPrice(price);
		this.author = author;
		this.description = description;
	}
}
