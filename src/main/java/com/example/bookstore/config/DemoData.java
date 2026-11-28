package com.example.bookstore.config;

import com.example.bookstore.book.BookCatalog;
import com.example.bookstore.book.BookService;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoData {
	@Bean
	ApplicationRunner initBooks(UserAccountManagement accounts, BookCatalog catalog, BookService books) {
		return args -> {
			if (accounts.findByUsername("cashier").isEmpty()) {
				accounts.create("cashier", UnencryptedPassword.of("BookDemo123!"), Role.of("CASHIER"));
			}
			if (catalog.count() == 0) {
				books.addBook("Clean Code", "9780132350884", "Robert C. Martin", 220000, 10);
				books.addBook("Refactoring", "9780134757599", "Martin Fowler", 280000, 8);
				books.addBook("Effective Java", "9780134685991", "Joshua Bloch", 250000, 5);
			}
		};
	}
}
