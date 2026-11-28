package com.example.bookstore.book;

import java.util.Optional;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/** Kế thừa CRUD của Catalog và thêm truy vấn dành riêng cho sách. */
public interface BookCatalog extends Catalog<Book> {
	Optional<Book> findByIsbn(String isbn);

	Streamable<Book> findByNameContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrAuthorContainingIgnoreCase(String name,
			String isbn, String author);
}
