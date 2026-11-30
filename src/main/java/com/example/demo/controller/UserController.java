
package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/users")
public class UserController {

	@Autowired
	private UserService userService;

	// Kiểm tra quyền ADMIN
	private boolean isAdmin(HttpSession session) {
		User account = (User) session.getAttribute("account");

		return account != null && "ADMIN".equals(account.getRole());
	}

	// Hiển thị danh sách người dùng
	@GetMapping
	public String listUsers(@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "page", defaultValue = "0") int page, HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		Page<User> userPage;
		
		int pageSize = 2;

		if (keyword.isBlank()) {
			userPage = userService.getAllUsers(PageRequest.of(page, pageSize));
		} else {
			userPage = userService.searchUsers(keyword, PageRequest.of(page, pageSize));
		}

		model.addAttribute("users", userPage.getContent());
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", userPage.getTotalPages());

		return "admin/user/list";
	}

	// Hiển thị form thêm người dùng
	@GetMapping("/add")
	public String addUserForm(HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		model.addAttribute("user", new User());

		return "admin/user/form";
	}

	// Hiển thị form chỉnh sửa người dùng
	@GetMapping("/edit/{id}")
	public String editUserForm(@PathVariable("id") int id, HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		User user = userService.getUserById(id);

		if (user == null) {
			return "redirect:/admin/users";
		}

		if ("mdviz".equals(user.getUsername())) {
			return "redirect:/admin/users";
		}

		user.setPassword("");

		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);
		model.addAttribute("user", user);

		return "admin/user/form";
	}

	// Lưu người dùng
	@PostMapping("/save")
	public String saveUser(@ModelAttribute("user") User user, HttpSession session, Model model) {

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		User account = (User) session.getAttribute("account");
		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		// Không cho ADMIN tự thay đổi quyền tài khoản của mình
		if (account.getId() == user.getId() && !"ADMIN".equals(user.getRole())) {
			model.addAttribute("user", user);
			model.addAttribute("error", "Bạn không thể tự thay đổi quyền ADMIN của mình!");
			return "admin/user/form";
		}

		String message;

		if (user.getId() == 0) {

			message = userService.addUser(user);

		} else {

			User existingUser = userService.getUserById(user.getId());

			// Không cho chỉnh sửa tài khoản ADMIN gốc
			if (existingUser == null || "mdviz".equals(existingUser.getUsername())) {
				model.addAttribute("user", user);
				model.addAttribute("error", "Không thể chỉnh sửa tài khoản ADMIN gốc!");
				return "admin/user/form";
			}

			message = userService.updateUser(user);
		}

		if (message.contains("thành công")) {
			return "redirect:/admin/users";
		}

		model.addAttribute("user", user);
		model.addAttribute("error", message);

		return "admin/user/form";
	}

	// Xóa người dùng
	@PostMapping("/delete/{id}")
	public String deleteUser(@PathVariable("id") int id, HttpSession session) {

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		User account = (User) session.getAttribute("account");

		// Không cho phép ADMIN tự xóa tài khoản đang đăng nhập
		if (account.getId() == id) {
			return "redirect:/admin/users";
		}

		User user = userService.getUserById(id);

		if (user == null) {
			return "redirect:/admin/users";
		}

		// Không cho phép xóa ADMIN gốc mdviz
		if ("mdviz".equals(user.getUsername())) {
			return "redirect:/admin/users";
		}

		userService.deleteUser(id);

		return "redirect:/admin/users";
	}
}
