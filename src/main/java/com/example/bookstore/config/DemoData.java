package com.example.bookstore.config;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.repository.BookCatalog;
import com.example.bookstore.service.BookService;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoData {
	@Bean
	ApplicationRunner init(UserAccountManagement accounts, BookCatalog catalog, BookService books) {
		return args -> {
			if (accounts.findByUsername("admin").isEmpty())
				accounts.create("admin", UnencryptedPassword.of("AdminDemo123!"), Role.of("ADMIN"));
			if (accounts.findByUsername("customer").isEmpty())
				accounts.create("customer", UnencryptedPassword.of("BookDemo123!"), Role.of("CUSTOMER"));
			if (catalog.count() == 0) {
				books.addBook(new BookForm("Clean Code", "9780132350884", "Robert C. Martin", 220000, 10,
						"Hướng dẫn viết mã nguồn dễ đọc, dễ hiểu và dễ bảo trì."));
				books.addBook(new BookForm("Refactoring", "9780134757599", "Martin Fowler", 280000, 8,
						"Các kỹ thuật cải thiện cấu trúc mã nguồn mà không thay đổi hành vi bên ngoài."));
				books.addBook(new BookForm("Effective Java", "9780134685991", "Joshua Bloch", 250000, 5,
						"Những thực hành thiết kế và lập trình Java hiệu quả."));
				books.addBook(new BookForm("Design Patterns", "9780201633610", "Erich Gamma và cộng sự", 320000, 7,
						"Các mẫu thiết kế hướng đối tượng kinh điển và cách áp dụng."));
			}
		};
	}
}
