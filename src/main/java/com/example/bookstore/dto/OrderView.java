package com.example.bookstore.dto;

import java.util.List;

public record OrderView(String id, String created, String status, String customer, long total, List<Line> lines) {
	public record Line(String name, int quantity, long subtotal) {
	}
}
