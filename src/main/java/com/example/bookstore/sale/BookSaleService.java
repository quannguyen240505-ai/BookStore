package com.example.bookstore.sale;

import java.util.ArrayList;
import java.util.List;
import com.example.bookstore.book.Book;
import com.example.bookstore.book.BookService;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookSaleService {
	private final BookService books;
	private final OrderManagement<Order> orders;
	private final UserAccountManagement accounts;

	public BookSaleService(BookService books, OrderManagement<Order> orders, UserAccountManagement accounts) {
		this.books = books;
		this.orders = orders;
		this.accounts = accounts;
	}

	/**
	 * Bán một đầu sách trong một đơn; SalesPoint tự trừ UniqueInventory khi hoàn
	 * tất.
	 */
	@Transactional
	public Order sell(String username, String isbn, int amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0.");
		Book book = books.findBook(isbn);
		Quantity quantity = Quantity.of(amount);
		if (!books.stockItem(book).hasSufficientQuantity(quantity))
			throw new IllegalArgumentException("Số lượng tồn kho không đủ.");
		var cashier = accounts.findByUsername(username)
				.orElseThrow(() -> new IllegalStateException("Không tìm thấy tài khoản thu ngân."));
		Order order = new Order(cashier.getId(), Cash.CASH);
		order.addOrderLine(book, quantity);
		order = orders.save(order);
		if (!orders.payOrder(order))
			throw new IllegalStateException("Không thể ghi nhận thanh toán.");
		orders.completeOrder(order);
		// Không gọi decreaseQuantity(): tránh trừ kho hai lần.
		return order;
	}

	@Transactional(readOnly = true)
	public List<OrderView> history() {
		List<OrderView> list = new ArrayList<>();
		for (Order order : orders.findBy(OrderStatus.COMPLETED)) {
			list.add(new OrderView(order.getId().toString(), order.getDateCreated().toString(),
					order.getOrderStatus().toString(), order.getTotal().getNumber().numberValueExact(Long.class)));
		}
		return list;
	}

	public record OrderView(String id, String created, String status, long total) {
	}
}
