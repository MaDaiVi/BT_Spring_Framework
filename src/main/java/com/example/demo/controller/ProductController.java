
package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.entity.User;
import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;

import java.io.IOException;
import java.util.Map;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Category;
import com.example.demo.service.CloudinaryService;

import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/products")
public class ProductController {

	@Autowired
	private CloudinaryService cloudinaryService;

	@Autowired
	private ProductService productService;

	// Kiểm tra quyền ADMIN
	private boolean isAdmin(HttpSession session) {

		User account = (User) session.getAttribute("account");

		return account != null && "ADMIN".equals(account.getRole());
	}

	// Hiển thị danh sách sản phẩm
	@GetMapping
	public String listProducts(@RequestParam(name = "keyword", defaultValue = "") String keyword,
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

		int pageSize = 2;

		Pageable pageable = PageRequest.of(page, pageSize);

		Page<Product> productPage = productService.searchProducts(keyword, pageable);

		model.addAttribute("products", productPage.getContent());
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", productPage.getTotalPages());

		return "admin/product/list";
	}

	// Hiển thị form thêm sản phẩm
	@GetMapping("/add")
	public String showAddForm(HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		model.addAttribute("product", new Product());
		model.addAttribute("categories", productService.getAllCategories());

		return "admin/product/form";
	}

	// Hiển thị form sửa sản phẩm
	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable("id") int id, HttpSession session, Model model) {

		User account = (User) session.getAttribute("account");

		if (account == null) {
			return "redirect:/login";
		}

		if (!isAdmin(session)) {
			return "redirect:/home";
		}

		Product product = productService.getProductById(id);

		if (product == null) {
			return "redirect:/admin/products";
		}

		model.addAttribute("account", account);
		model.addAttribute("isAdmin", true);

		model.addAttribute("product", product);
		model.addAttribute("categories", productService.getAllCategories());

		return "admin/product/form";
	}

	@PostMapping("/save")
	public String saveProduct(@ModelAttribute("product") Product formProduct,
			@RequestParam("categoryId") int categoryId, @RequestParam("image") MultipartFile image, HttpSession session)
			throws IOException {

		// Kiểm tra quyền ADMIN
		if (!isAdmin(session)) {
			if (session.getAttribute("account") == null) {
				return "redirect:/login";
			}
			return "redirect:/home";
		}

		Product product;

		// Kiểm tra thêm mới hay cập nhật
		if (formProduct.getId() == 0) {
			product = new Product();
		} else {
			product = productService.getProductById(formProduct.getId());

			if (product == null) {
				return "redirect:/admin/products";
			}
		}

		// Lấy danh mục được chọn
		Category category = productService.getCategoryById(categoryId);

		if (category == null) {
			return "redirect:/admin/products";
		}

		// Cập nhật thông tin sản phẩm
		product.setName(formProduct.getName());
		product.setDescription(formProduct.getDescription());
		product.setPrice(formProduct.getPrice());
		product.setStock(formProduct.getStock());
		product.setCategory(category);

		// Nếu ADMIN chọn ảnh mới
		if (image != null && !image.isEmpty()) {

			// Lưu mã ảnh cũ để xóa sau
			String oldPublicId = product.getImagePublicId();

			// Upload ảnh mới
			Map<?, ?> result = cloudinaryService.uploadImage(image);

			String imageUrl = result.get("secure_url").toString();
			String imagePublicId = result.get("public_id").toString();

			product.setImageUrl(imageUrl);
			product.setImagePublicId(imagePublicId);

			// Lưu sản phẩm vào database
			productService.saveProduct(product);

			// Xóa ảnh cũ sau khi lưu thành công
			if (oldPublicId != null && !oldPublicId.isBlank()) {
				cloudinaryService.deleteImage(oldPublicId);
			}

		} else {
			// Không chọn ảnh mới thì giữ ảnh cũ
			productService.saveProduct(product);
		}

		return "redirect:/admin/products";
	}

	@PostMapping("/delete/{id}")
	public String deleteProduct(@PathVariable("id") int id, HttpSession session) throws IOException {

		// Kiểm tra quyền ADMIN
		if (!isAdmin(session)) {
			if (session.getAttribute("account") == null) {
				return "redirect:/login";
			}
			return "redirect:/home";
		}

		// Tìm sản phẩm cần xóa
		Product product = productService.getProductById(id);

		if (product == null) {
			return "redirect:/admin/products";
		}

		// Xóa ảnh trên Cloudinary nếu có
		if (product.getImagePublicId() != null && !product.getImagePublicId().isBlank()) {

			cloudinaryService.deleteImage(product.getImagePublicId());
		}

		// Xóa sản phẩm trong database
		productService.deleteProduct(id);

		return "redirect:/admin/products";
	}
}
