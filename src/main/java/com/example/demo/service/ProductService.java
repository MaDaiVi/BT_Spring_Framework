
package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Product;
import com.example.demo.entity.Category;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.CategoryRepository;

@Service
public class ProductService {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	// Lấy tất cả sản phẩm có phân trang
	public Page<Product> getAllProducts(Pageable pageable) {
		return productRepository.findAll(pageable);
	}

	// Lấy sản phẩm theo ID
	public Product getProductById(int id) {
		return productRepository.findById(id).orElse(null);
	}

	// Lấy danh sách Category
	public java.util.List<Category> getAllCategories() {
		return categoryRepository.findAll();
	}

	// Thêm hoặc cập nhật sản phẩm
	public Product saveProduct(Product product) {
		return productRepository.save(product);
	}

	// Xóa sản phẩm
	public void deleteProduct(int id) {
		productRepository.deleteById(id);
	}

	// Tìm kiếm sản phẩm và phân trang
	public Page<Product> searchProducts(String keyword, Pageable pageable) {

		if (keyword == null) {
			keyword = "";
		}

		return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword,
				pageable);
	}
	
	public Category getCategoryById(int id) {
	    return categoryRepository.findById(id).orElse(null);
	}
	
	public java.util.List<Product> getAllProducts() {
	    return productRepository.findAll();
	}

    // Tìm kiếm và lọc sản phẩm dành cho trang chủ
    public Page<Product> searchHomeProducts(
            String keyword,
            Integer categoryId,
            Pageable pageable) {

        if (keyword == null) {
            keyword = "";
        }

        return productRepository.searchHomeProducts(
                keyword,
                categoryId,
                pageable
        );
    }

}
