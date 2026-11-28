package com.example.bookstore.controller;

import com.example.bookstore.service.CartService;
import com.example.bookstore.service.OrderService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {
	private final CartService cart;
	private final OrderService orders;

	public OrderController(CartService cart, OrderService orders) {
		this.cart = cart;
		this.orders = orders;
	}

	@GetMapping("/checkout")
	String checkout(Model model) {
		model.addAttribute("cart", cart.view());
		return "order/checkout";
	}

	@PostMapping("/checkout")
	String checkout(Principal user, RedirectAttributes flash) {
		try {
			orders.checkout(user.getName(), cart.snapshot());
			cart.clear();
			flash.addFlashAttribute("success", "Đặt hàng thành công (thanh toán mô phỏng).");
			return "redirect:/orders";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
			return "redirect:/cart";
		}
	}

	@GetMapping("/orders")
	String history(Principal user, Model model) {
		model.addAttribute("orders", orders.history(user.getName()));
		return "order/history";
	}
}
