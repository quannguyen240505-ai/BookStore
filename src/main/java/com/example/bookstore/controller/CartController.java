package com.example.bookstore.controller;

import com.example.bookstore.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CartController {
	private final CartService cart;

	public CartController(CartService cart) {
		this.cart = cart;
	}

	@GetMapping("/cart")
	String view(Model model) {
		model.addAttribute("cart", cart.view());
		return "cart/cart";
	}

	@PostMapping("/cart/add")
	String add(@RequestParam String isbn, @RequestParam int quantity, RedirectAttributes flash) {
		try {
			cart.add(isbn, quantity);
			flash.addFlashAttribute("success", "Đã thêm vào giỏ hàng.");
		} catch (IllegalArgumentException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/books/" + isbn;
	}

	@PostMapping("/cart/update")
	String update(@RequestParam String isbn, @RequestParam int quantity, RedirectAttributes flash) {
		try {
			cart.update(isbn, quantity);
			flash.addFlashAttribute("success", "Đã cập nhật giỏ hàng.");
		} catch (IllegalArgumentException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/cart";
	}
}
