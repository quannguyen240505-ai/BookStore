package com.example.bookstore.book;

import java.util.ArrayList;
import java.util.List;
import javax.money.Monetary;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
	private final BookCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	public BookService(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.catalog = catalog;
		this.inventory = inventory;
	}

	@Transactional
	public Book addBook(String name, String isbn, String author, long price, int stock) {
		String code = isbn.strip().replace("-", "").replace(" ", "").toUpperCase(java.util.Locale.ROOT);
		if (name.isBlank() || author.isBlank() || !code.matches("(?:[0-9]{9}[0-9X]|[0-9]{13})"))
			throw new IllegalArgumentException("Tên, tác giả và ISBN 10/13 ký tự phải hợp lệ.");
		if (price <= 0 || stock < 0)
			throw new IllegalArgumentException("Giá phải dương, tồn kho không âm.");
		if (catalog.findByIsbn(code).isPresent())
			throw new IllegalArgumentException("ISBN đã tồn tại.");
		Book book = catalog.save(new Book(name.strip(),
				Monetary.getDefaultAmountFactory().setCurrency("VND").setNumber(price).create(), code, author.strip()));
		inventory.save(new UniqueInventoryItem(book, Quantity.of(stock)));
		return book;
	}

	@Transactional(readOnly = true)
	public Book findBook(String isbn) {
		return catalog.findByIsbn(isbn).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách."));
	}

	@Transactional
	public void restock(String isbn, int amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Số lượng nhập phải lớn hơn 0.");
		UniqueInventoryItem item = stockItem(findBook(isbn));
		item.increaseQuantity(Quantity.of(amount));
		inventory.save(item);
	}

	public UniqueInventoryItem stockItem(Book book) {
		return inventory.findByProduct(book).orElseThrow(() -> new IllegalStateException("Chưa có bản ghi tồn kho."));
	}

	@Transactional(readOnly = true)
	public List<BookView> search(String keyword) {
		String q = keyword == null ? "" : keyword.strip();
		Iterable<Book> matches = q.isEmpty() ? catalog.findAll()
				: catalog.findByNameContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, q);
		List<BookView> result = new ArrayList<>();
		for (Book book : matches) {
			result.add(new BookView(book.getName(), book.getIsbn(), book.getAuthor(),
					book.getPrice().getNumber().numberValueExact(Long.class),
					stockItem(book).getQuantity().getAmount().intValueExact()));
		}
		return result;
	}

	public record BookView(String name, String isbn, String author, long price, int stock) {
	}
}
