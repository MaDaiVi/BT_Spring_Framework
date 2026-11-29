
package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.User;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@GetMapping("/home")
	public String home(HttpSession session, Model model) {

		if (session.getAttribute("account") == null) {
			return "redirect:/login";
		}

		User account = (User) session.getAttribute("account");

		model.addAttribute("account", account);

		boolean isAdmin = "ADMIN".equals(account.getRole());
		model.addAttribute("isAdmin", isAdmin);

		// Lấy sản phẩm từ database
		model.addAttribute("products", productService.getAllProducts());

		// Lấy danh mục từ database
		model.addAttribute("categories", categoryService.getAllCategories());

		return "home";
	}
}
