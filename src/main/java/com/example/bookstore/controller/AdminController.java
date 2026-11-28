package com.example.bookstore.controller;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Khu vực ADMIN: chỉ quản lý danh mục và tồn kho. */
@Controller
@RequestMapping("/admin")
public class AdminController {

	private final BookService books;

	public AdminController(BookService books) {
		this.books = books;
	}

	@GetMapping
	String index() {
		return "redirect:/admin/books";
	}

	@GetMapping("/books")
	String books(@RequestParam(defaultValue = "") String q, Model model) {
		model.addAttribute("books", books.search(q));
		model.addAttribute("q", q);
		return "admin/books";
	}

	@GetMapping("/books/new")
	String add() {
		return "admin/book-form";
	}

	@GetMapping("/books/{isbn}/edit")
	String edit(@PathVariable String isbn, Model model) {
		model.addAttribute("book", books.detail(isbn));
		return "admin/book-form";
	}

	@PostMapping("/books")
	String save(@RequestParam String name, @RequestParam String isbn, @RequestParam String author,
			@RequestParam long price, @RequestParam(defaultValue = "0") int stock,
			@RequestParam(defaultValue = "") String description, @RequestParam(defaultValue = "false") boolean editing,
			RedirectAttributes flash) {
		try {
			var form = new BookForm(name, isbn, author, price, stock, description);
			if (editing) {
				books.update(form);
			} else {
				books.addBook(form);
			}
			flash.addFlashAttribute("success", "Đã lưu sách.");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/admin/books";
	}

	@PostMapping("/stock")
	String stock(@RequestParam String isbn, @RequestParam int quantity, RedirectAttributes flash) {
		try {
			books.restock(isbn, quantity);
			flash.addFlashAttribute("success", "Đã nhập kho.");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/admin/books";
	}
}
