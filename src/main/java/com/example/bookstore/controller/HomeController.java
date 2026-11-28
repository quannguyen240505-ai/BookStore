package com.example.bookstore.controller;

import com.example.bookstore.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	private final BookService books;

	public HomeController(BookService books) {
		this.books = books;
	}

	@GetMapping("/")
	String home(Model model) {
		model.addAttribute("books", books.search("").stream().limit(4).toList());
		return "home";
	}
}
