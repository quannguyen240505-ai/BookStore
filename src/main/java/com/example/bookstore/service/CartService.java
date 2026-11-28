package com.example.bookstore.service;

import com.example.bookstore.dto.CartView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Giỏ theo session; chỉ giữ ISBN và số lượng, không giữ entity JPA qua request.
 */
@Service
@SessionScope
public class CartService {
	private final BookService books;
	private final Map<String, Integer> quantities = new LinkedHashMap<>();

	public CartService(BookService books) {
		this.books = books;
	}

	public synchronized void add(String isbn, int amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
		var book = books.detail(isbn);
		long total = (long) quantities.getOrDefault(book.isbn(), 0) + amount;
		if (total > book.stock())
			throw new IllegalArgumentException("Không đủ tồn kho.");
		quantities.put(book.isbn(), (int) total);
	}

	public synchronized void update(String isbn, int amount) {
		if (amount < 0)
			throw new IllegalArgumentException("Số lượng không được âm.");
		if (amount == 0) {
			quantities.remove(isbn);
			return;
		}
		if (!quantities.containsKey(isbn))
			throw new IllegalArgumentException("Sách không có trong giỏ.");
		var book = books.detail(isbn);
		if (amount > book.stock())
			throw new IllegalArgumentException("Không đủ tồn kho.");
		quantities.put(isbn, amount);
	}

	public synchronized Map<String, Integer> snapshot() {
		return new LinkedHashMap<>(quantities);
	}

	public synchronized void clear() {
		quantities.clear();
	}

	public synchronized CartView view() {
		var lines = new ArrayList<CartView.Line>();
		long total = 0;
		for (var entry : quantities.entrySet()) {
			var b = books.detail(entry.getKey());
			long subtotal = Math.multiplyExact(b.price(), entry.getValue());
			total = Math.addExact(total, subtotal);
			lines.add(new CartView.Line(b, entry.getValue(), subtotal));
		}
		return new CartView(lines, total);
	}
}
