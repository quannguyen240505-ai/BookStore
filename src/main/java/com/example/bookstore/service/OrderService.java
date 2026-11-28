package com.example.bookstore.service;

import com.example.bookstore.dto.OrderView;
import com.example.bookstore.model.BookOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final BookService books;
	private final InventoryService inventory;
	private final OrderManagement<Order> orders;
	private final UserAccountManagement accounts;

	public OrderService(BookService books, InventoryService inventory, OrderManagement<Order> orders,
			UserAccountManagement accounts) {
		this.books = books;
		this.inventory = inventory;
		this.orders = orders;
		this.accounts = accounts;
	}

	@Transactional
	public OrderView checkout(String username, Map<String, Integer> quantities) {
		if (quantities.isEmpty()) {
			throw new IllegalArgumentException("Giỏ hàng đang trống.");
		}
		UserAccount customer = account(username);
		Cart cart = new Cart();
		for (var entry : quantities.entrySet()) {
			var book = books.findBook(entry.getKey());
			inventory.requireAvailable(book, entry.getValue());
			cart.addOrUpdateItem(book, Quantity.of(entry.getValue()));
		}

		// Dùng lại Cart và OrderManagement của SalesPoint.
		BookOrder order = new BookOrder(customer.getId());
		cart.addItemsTo(order);
		Order saved = orders.save(order);

		// MVP chỉ mô phỏng thanh toán, không thu tiền thật.
		if (!orders.payOrder(saved)) {
			throw new IllegalStateException("Không thể ghi nhận thanh toán.");
		}
		orders.completeOrder(saved); // SalesPoint cập nhật UniqueInventory.
		return view(saved);
	}

	@Transactional(readOnly = true)
	public List<OrderView> history(String username) {
		List<OrderView> result = new ArrayList<>();
		// Chỉ truy vấn đơn thuộc tài khoản đang đăng nhập.
		for (Order order : orders.findBy(account(username))) {
			if (order instanceof BookOrder) {
				result.add(view(order));
			}
		}
		return result;
	}

	private UserAccount account(String username) {
		return accounts.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
	}

	private OrderView view(Order order) {
		var lines = new ArrayList<OrderView.Line>();
		for (var line : order.getOrderLines()) {
			lines.add(new OrderView.Line(line.getProductName(), line.getQuantity().getAmount().intValueExact(),
					line.getPrice().getNumber().numberValueExact(Long.class)));
		}
		String owner = accounts.get(order.getUserAccountIdentifier()).map(UserAccount::getUsername)
				.orElse("Không xác định");
		return new OrderView(order.getId().toString(), order.getDateCreated().toString(),
				order.getOrderStatus().toString(), owner, order.getTotal().getNumber().numberValueExact(Long.class),
				lines);
	}
}
