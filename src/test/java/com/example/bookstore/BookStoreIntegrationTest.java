package com.example.bookstore;

import com.example.bookstore.book.BookService;
import com.example.bookstore.sale.BookSaleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:bookstoretest;DB_CLOSE_DELAY=-1",
		"spring.jpa.hibernate.ddl-auto=create-drop" })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BookStoreIntegrationTest {
	@Autowired
	BookService books;
	@Autowired
	BookSaleService sales;

	@Test
	void addFindRestockAndSell() {
		String isbn = "9780000000019";
		books.addBook("Sách kiểm thử", isbn, "Tác giả thử", 100000, 5);
		assertThat(books.search(isbn)).hasSize(1);
		assertThat(books.search("Tác giả thử")).hasSize(1);
		books.restock(isbn, 2);
		assertThat(books.search(isbn).getFirst().stock()).isEqualTo(7);
		var order = sales.sell("cashier", isbn, 3);
		assertThat(order.getTotal().getNumber().numberValueExact(Long.class)).isEqualTo(300000L);
		assertThat(books.search(isbn).getFirst().stock()).isEqualTo(4);
		assertThat(sales.history()).anyMatch(row -> row.id().equals(order.getId().toString()));
	}

	@Test
	void rejectsInsufficientStockAndInvalidQuantity() {
		String isbn = "9780000000026";
		books.addBook("Sách hết hàng", isbn, "Tác giả", 50000, 0);
		assertThatThrownBy(() -> sales.sell("cashier", isbn, 1)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> sales.sell("cashier", isbn, 0)).isInstanceOf(IllegalArgumentException.class);
		assertThat(books.search(isbn).getFirst().stock()).isZero();
	}

	@Test
	void rejectsDuplicateIsbn() {
		String isbn = "9780000000033";
		books.addBook("Sách A", isbn, "Tác giả", 50000, 2);
		assertThatThrownBy(() -> books.addBook("Sách B", isbn, "Tác giả", 60000, 1))
				.isInstanceOf(IllegalArgumentException.class);
		assertThat(books.search(isbn)).hasSize(1);
	}
}
