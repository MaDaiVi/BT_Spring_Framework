
package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
	public String home(HttpSession session, Model model,
			@RequestParam(name = "keyword", required = false) String keyword,
			@RequestParam(name = "categoryId", required = false) Integer categoryId) {

		if (session.getAttribute("account") == null) {
			return "redirect:/login";
		}

		User account = (User) session.getAttribute("account");

		model.addAttribute("account", account);

		boolean isAdmin = "ADMIN".equals(account.getRole());
		model.addAttribute("isAdmin", isAdmin);

		// Chuẩn hóa từ khóa tìm kiếm
		if (keyword == null) {
			keyword = "";
		}

		// Tìm kiếm và lọc sản phẩm
		model.addAttribute("products",
				productService.searchHomeProducts(keyword, categoryId, PageRequest.of(0, 12)).getContent());

		// Lấy danh sách danh mục
		model.addAttribute("categories", categoryService.getAllCategories());

		// Lưu trạng thái tìm kiếm và danh mục đang chọn
		model.addAttribute("keyword", keyword);
		model.addAttribute("selectedCategoryId", categoryId);

		return "home";
	}
}
