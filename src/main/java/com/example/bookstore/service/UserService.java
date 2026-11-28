package com.example.bookstore.service;

import com.example.bookstore.dto.RegisterForm;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
	private final UserAccountManagement accounts;

	public UserService(UserAccountManagement accounts) {
		this.accounts = accounts;
	}

	@Transactional
	public void register(RegisterForm form) {
		String username = form.username() == null ? "" : form.username().strip();
		if (!username.matches("[A-Za-z0-9_.-]{3,30}"))
			throw new IllegalArgumentException("Tên đăng nhập phải gồm 3–30 chữ, số, dấu chấm, gạch hoặc gạch dưới.");
		if (form.password() == null || form.password().length() < 8 || form.password().length() > 72
				|| !form.password().equals(form.confirmation()))
			throw new IllegalArgumentException("Mật khẩu 8–72 ký tự và xác nhận phải trùng khớp.");
		if (accounts.findByUsername(username).isPresent())
			throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
		accounts.create(username, UnencryptedPassword.of(form.password()), Role.of("CUSTOMER"));
	}
}
