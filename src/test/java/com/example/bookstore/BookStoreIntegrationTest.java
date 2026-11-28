package com.example.bookstore;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.service.BookService;
import com.example.bookstore.service.OrderService;
import com.example.bookstore.service.UserService;
import com.example.bookstore.dto.RegisterForm;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:bookstorewebtest;DB_CLOSE_DELAY=-1",
		"spring.jpa.hibernate.ddl-auto=create-drop" })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BookStoreIntegrationTest {
	@Autowired
	BookService books;
	@Autowired
	OrderService orders;
	@Autowired
	UserService users;

	@Test
	void orderUsesVndAndUpdatesInventory() {
		String a = "9780000000019", b = "9780000000026";
		books.addBook(new BookForm("Test A", a, "Author A", 100000, 5, ""));
		books.addBook(new BookForm("Test B", b, "Author B", 50000, 4, ""));
		var order = orders.checkout("customer", Map.of(a, 2, b, 1));
		assertThat(order.total()).isEqualTo(250000);
		assertThat(order.status()).isEqualTo("COMPLETED");
		assertThat(books.detail(a).stock()).isEqualTo(3);
		assertThat(books.detail(b).stock()).isEqualTo(3);
		assertThat(orders.history("customer")).anyMatch(o -> o.id().equals(order.id()));
	}

	@Test
	void rejectsInsufficientStock() {
		String isbn = "9780000000033";
		books.addBook(new BookForm("Out of stock", isbn, "Author", 50000, 0, ""));
		assertThatThrownBy(() -> orders.checkout("customer", Map.of(isbn, 1)))
				.isInstanceOf(IllegalArgumentException.class);
		assertThat(books.detail(isbn).stock()).isZero();
	}

	@Test
	void rejectsDuplicateIsbn() {
		String isbn = "9780000000040";
		var f = new BookForm("Duplicate", isbn, "Author", 50000, 2, "");
		books.addBook(f);
		assertThatThrownBy(() -> books.addBook(f)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void rejectsEmptyCart() {
		assertThatThrownBy(() -> orders.checkout("customer", Map.of())).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void registrationAndOrderOwnership() {
		users.register(new RegisterForm("another_reader", "ReaderDemo123!", "ReaderDemo123!"));
		assertThat(orders.history("another_reader")).isEmpty();
	}
}
