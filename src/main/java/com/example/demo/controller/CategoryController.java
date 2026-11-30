package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.User;
import com.example.demo.service.CategoryService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entity.Category;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

	@Autowired
	private CategoryService categoryService;

	@GetMapping
	public String listCategories(@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "page", defaultValue = "0") int page, HttpSession session, Model model) {

		User user = (User) session.getAttribute("account");

		if (user == null) {
			return "redirect:/login";
		}

		if (!"ADMIN".equals(user.getRole())) {
			return "redirect:/home";
		}
		model.addAttribute("account", user);
		model.addAttribute("isAdmin", true);

		int pageSize = 2;

		Pageable pageable = PageRequest.of(page, pageSize);

		Page<Category> categoryPage = categoryService.searchCategories(keyword, pageable);

		model.addAttribute("categories", categoryPage.getContent());
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", categoryPage.getTotalPages());

		return "admin/category/list";
	}

	@GetMapping("/add")
	public String showAddForm(HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!"ADMIN".equals(account.getRole())) {
			return "redirect:/home";
		}
		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		model.addAttribute("category", new Category());

		return "admin/category/form";
	}

	@PostMapping("/save")
	public String saveCategory(@ModelAttribute("category") Category category, HttpSession session) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!"ADMIN".equals(account.getRole())) {
			return "redirect:/home";
		}

		categoryService.saveCategory(category);

		return "redirect:/admin/categories";
	}

	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable("id") int id, HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!"ADMIN".equals(account.getRole())) {
			return "redirect:/home";
		}
		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		Category category = categoryService.getCategoryById(id);

		if (category == null) {
			return "redirect:/admin/categories";
		}

		model.addAttribute("category", category);

		return "admin/category/form";
	}

	@PostMapping("/delete/{id}")
	public String deleteCategory(@PathVariable("id") int id, HttpSession session) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!"ADMIN".equals(account.getRole())) {
			return "redirect:/home";
		}

		categoryService.deleteCategory(id);

		return "redirect:/admin/categories";
	}
}