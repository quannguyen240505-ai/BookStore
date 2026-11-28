package com.example.bookstore.service;

import com.example.bookstore.model.Book;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
	private final UniqueInventory<UniqueInventoryItem> inventory;

	public InventoryService(UniqueInventory<UniqueInventoryItem> inventory) {
		this.inventory = inventory;
	}

	@Transactional
	public void initialize(Book book, int quantity) {
		if (quantity < 0)
			throw new IllegalArgumentException("Tồn kho không được âm.");
		inventory.save(new UniqueInventoryItem(book, Quantity.of(quantity)));
	}

	public int available(Book book) {
		return item(book).getQuantity().getAmount().intValueExact();
	}

	public void requireAvailable(Book book, int quantity) {
		if (quantity <= 0 || !item(book).hasSufficientQuantity(Quantity.of(quantity)))
			throw new IllegalArgumentException("Số lượng không hợp lệ hoặc không đủ tồn kho: " + book.getName());
	}

	@Transactional
	public void restock(Book book, int amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Số lượng nhập phải lớn hơn 0.");
		var item = item(book);
		item.increaseQuantity(Quantity.of(amount));
		inventory.save(item);
	}

	private UniqueInventoryItem item(Book book) {
		return inventory.findByProduct(book).orElseThrow(() -> new IllegalStateException("Chưa có bản ghi tồn kho."));
	}
}
