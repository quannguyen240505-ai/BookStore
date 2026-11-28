package com.example.bookstore.repository;

import java.util.Optional;
import com.example.bookstore.model.Book;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface BookCatalog extends Catalog<Book> {
	Optional<Book> findByIsbn(String isbn);

	Streamable<Book> findByNameContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrAuthorContainingIgnoreCase(
			String name,
			String isbn, 
			String author);
}
