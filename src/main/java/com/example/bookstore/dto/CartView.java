package com.example.bookstore.dto;

import java.util.List;

public record CartView(List<Line> lines, long total) {
	public record Line(BookView book, int quantity, long subtotal) {
	}
}
