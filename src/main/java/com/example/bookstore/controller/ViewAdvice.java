package com.example.bookstore.controller;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class ViewAdvice {
	@ModelAttribute
	void roles(Authentication auth, Model model) {
		boolean admin = auth != null
				&& auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
		boolean customer = auth != null
				&& auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
		model.addAttribute("isAdmin", admin);
		model.addAttribute("isCustomer", customer);
		model.addAttribute("signedIn", admin || customer);
	}
}
