package com.example.bookstore.controller;

import com.example.bookstore.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BookController {
	private final BookService books;

	public BookController(BookService books) {
		this.books = books;
	}

	@GetMapping("/books")
	String catalog(@RequestParam(defaultValue = "") String q, Model model) {
		model.addAttribute("books", books.search(q));
		model.addAttribute("q", q);
		return "book/catalog";
	}

	@GetMapping("/books/{isbn}")
	String detail(@PathVariable String isbn, Model model) {
		model.addAttribute("book", books.detail(isbn));
		return "book/detail";
	}
}
