package com.example.bookstore.service;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.dto.BookView;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookCatalog;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.javamoney.moneta.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
	private final BookCatalog catalog;
	private final InventoryService inventory;

	public BookService(BookCatalog catalog, InventoryService inventory) {
		this.catalog = catalog;
		this.inventory = inventory;
	}

	@Transactional
	public Book addBook(BookForm form) {
		validate(form);
		String isbn = normalize(form.isbn());
		if (!isbn.matches("(?:[0-9]{9}[0-9X]|[0-9]{13})"))
			throw new IllegalArgumentException("ISBN phải có 10 hoặc 13 ký tự hợp lệ.");
		if (catalog.findByIsbn(isbn).isPresent())
			throw new IllegalArgumentException("ISBN đã tồn tại.");
		if (form.stock() < 0)
			throw new IllegalArgumentException("Tồn kho không được âm.");
		Book book = catalog.save(new Book(form.name().strip(), Money.of(form.price(), "VND"), isbn,
				form.author().strip(), description(form.description())));
		inventory.initialize(book, form.stock());
		return book;
	}

	@Transactional
	public void update(BookForm form) {
		validate(form);
		Book book = findBook(form.isbn());
		book.updateDetails(form.name().strip(), Money.of(form.price(), "VND"), form.author().strip(),
				description(form.description()));
		catalog.save(book);
	}

	@Transactional(readOnly = true)
	public Book findBook(String isbn) {
		return catalog.findByIsbn(normalize(isbn))
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách."));
	}

	@Transactional(readOnly = true)
	public BookView detail(String isbn) {
		return view(findBook(isbn));
	}

	@Transactional(readOnly = true)
	public List<BookView> search(String keyword) {
		String q = keyword == null ? "" : keyword.strip();
		Iterable<Book> matches = q.isEmpty() ? catalog.findAll()
				: catalog.findByNameContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, q);
		List<BookView> result = new ArrayList<>();
		for (Book b : matches)
			result.add(view(b));
		return result;
	}

	@Transactional
	public void restock(String isbn, int amount) {
		inventory.restock(findBook(isbn), amount);
	}

	private BookView view(Book b) {
		return new BookView(b.getName(), b.getIsbn(), b.getAuthor(),
				b.getPrice().getNumber().numberValueExact(Long.class), inventory.available(b), b.getDescription());
	}

	private static String normalize(String isbn) {
		return isbn == null ? "" : isbn.strip().replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
	}

	private static String description(String value) {
		return value == null ? "" : value.strip();
	}

	private static void validate(BookForm f) {
		if (f.name() == null || f.name().isBlank() || f.name().length() > 255 || f.author() == null
				|| f.author().isBlank() || f.author().length() > 255 || f.price() <= 0
				|| description(f.description()).length() > 2000)
			throw new IllegalArgumentException("Tên, tác giả, giá và mô tả phải hợp lệ (mô tả tối đa 2000 ký tự).");
	}
}
