package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.entity.Category;

@SpringBootApplication
public class BtSpringFrameworkApplication {

	public static void main(String[] args) {
		SpringApplication.run(BtSpringFrameworkApplication.class, args);
	}
	@Bean
	CommandLineRunner testCategory(CategoryRepository categoryRepository) {
	    return args -> {
	        System.out.println("===== CATEGORY LIST =====");

	        for (Category category : categoryRepository.findAll()) {
	            System.out.println(
	                category.getId() + " - " + category.getName()
	            );
	        }
	    };
	}

}
