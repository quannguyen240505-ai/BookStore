package com.example.bookstore.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import javax.money.MonetaryAmount;
import org.salespointframework.catalog.Product;

/** Mở rộng Product; không khai báo lại id, name hay price. */
@Entity
public class Book extends Product {
	@Column(unique = true, length = 20)
	private String isbn;
	private String author;

	protected Book() {
	} // JPA

	public Book(String name, MonetaryAmount price, String isbn, String author) {
		super(name, price);
		this.isbn = isbn;
		this.author = author;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getAuthor() {
		return author;
	}
}
