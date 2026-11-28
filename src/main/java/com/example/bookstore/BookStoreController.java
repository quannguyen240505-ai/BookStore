package com.example.bookstore;

import java.security.Principal;
import com.example.bookstore.book.BookService;
import com.example.bookstore.sale.BookSaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookStoreController {
	private final BookService books;
	private final BookSaleService sales;

	public BookStoreController(BookService books, BookSaleService sales) {
		this.books = books;
		this.sales = sales;
	}

	@GetMapping("/")
	String home(@RequestParam(defaultValue = "") String q, Model model) {
		model.addAttribute("books", books.search(q));
		model.addAttribute("q", q);
		return "books";
	}

	@PostMapping("/books")
	String add(@RequestParam String name, @RequestParam String isbn, @RequestParam String author,
			@RequestParam long price, @RequestParam int stock, RedirectAttributes flash) {
		try {
			books.addBook(name, isbn, author, price, stock);
			flash.addFlashAttribute("success", "Đã thêm sách.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/";
	}

	@PostMapping("/stock")
	String restock(@RequestParam String isbn, @RequestParam int amount, RedirectAttributes flash) {
		try {
			books.restock(isbn, amount);
			flash.addFlashAttribute("success", "Đã nhập thêm sách.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/";
	}

	@PostMapping("/sales")
	String sell(@RequestParam String isbn, @RequestParam int amount, Principal user, RedirectAttributes flash) {
		try {
			var order = sales.sell(user.getName(), isbn, amount);
			flash.addFlashAttribute("success", "Đã bán sách. Tổng tiền: " + order.getTotal());
		} catch (IllegalArgumentException | IllegalStateException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/";
	}

	@GetMapping("/orders")
	String orders(Model model) {
		var orders = sales.history();
		model.addAttribute("orders", orders);
		model.addAttribute("revenue", orders.stream().mapToLong(BookSaleService.OrderView::total).sum());
		return "orders";
	}
}
