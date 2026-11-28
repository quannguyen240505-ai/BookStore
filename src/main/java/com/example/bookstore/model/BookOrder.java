package com.example.bookstore.model;

import jakarta.persistence.Entity;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.Money;
import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

/**
 * SalesPoint 10.0.0 dùng ZERO_EURO cho tập dòng trống. Bản mở rộng này nhất
 * quán VND.
 */
@Entity
public class BookOrder extends Order {
	protected BookOrder() {
		super();
	}

	public BookOrder(UserAccountIdentifier customerId) {
		super(customerId, Cash.CASH);
	}

	@Override
	public MonetaryAmount getTotal() {
		MonetaryAmount zero = Money.of(0, "VND");
		MonetaryAmount items = getOrderLines().stream().map(line -> line.getPrice()).reduce(zero, MonetaryAmount::add);
		MonetaryAmount charges = getAllChargeLines().stream().map(line -> line.getPrice()).reduce(zero,
				MonetaryAmount::add);
		return items.add(charges);
	}
}
