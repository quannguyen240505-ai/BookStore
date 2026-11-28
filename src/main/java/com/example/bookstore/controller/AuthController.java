package com.example.bookstore.controller;

import com.example.bookstore.dto.RegisterForm;
import com.example.bookstore.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
	private final UserService users;

	public AuthController(UserService users) {
		this.users = users;
	}

	@GetMapping("/login")
	String login() {
		return "auth/login";
	}

	@GetMapping("/register")
	String register() {
		return "auth/register";
	}

	@PostMapping("/register")
	String register(@RequestParam String username, @RequestParam String password, @RequestParam String confirmation,
			RedirectAttributes flash) {
		try {
			users.register(new RegisterForm(username, password, confirmation));
			flash.addFlashAttribute("success", "Đăng ký thành công. Mời bạn đăng nhập.");
			return "redirect:/login";
		} catch (IllegalArgumentException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
			return "redirect:/register";
		}
	}
}
