
package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	// Đăng ký tài khoản
	public String register(User user) {
		if (userRepository.existsByUsername(user.getUsername())) {
			return "Tên đăng nhập đã tồn tại!";
		}

		if (userRepository.existsByEmail(user.getEmail())) {
			return "Email đã được sử dụng!";
		}

		user.setRole("USER");
		user.setPassword(passwordEncoder.encode(user.getPassword()));

		userRepository.save(user);

		return "Đăng ký thành công!";
	}

	// Đăng nhập
	public User login(String username, String password) {
		User user = userRepository.findByUsername(username);

		if (user != null && passwordEncoder.matches(password, user.getPassword())) {
			return user;
		}

		return null;
	}

	// Lấy danh sách người dùng có phân trang
	public Page<User> getAllUsers(Pageable pageable) {
		return userRepository.findAll(pageable);
	}

	// Tìm kiếm người dùng
	public Page<User> searchUsers(String keyword, Pageable pageable) {
		return userRepository
				.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(keyword,
						keyword, keyword, pageable);
	}

	// Lấy người dùng theo ID
	public User getUserById(int id) {
		return userRepository.findById(id).orElse(null);
	}

	// Thêm người dùng
	public String addUser(User user) {

		if (userRepository.existsByUsername(user.getUsername())) {
			return "Tên đăng nhập đã tồn tại!";
		}

		if (userRepository.existsByEmail(user.getEmail())) {
			return "Email đã được sử dụng!";
		}

		user.setPassword(passwordEncoder.encode(user.getPassword()));

		userRepository.save(user);

		return "Thêm người dùng thành công!";
	}

	// Cập nhật người dùng
	public String updateUser(User user) {

		User existingUser = userRepository.findById(user.getId()).orElse(null);

		if (existingUser == null) {
			return "Không tìm thấy người dùng!";
		}

		// Kiểm tra username có bị trùng với tài khoản khác không
		User usernameUser = userRepository.findByUsername(user.getUsername());

		if (usernameUser != null && usernameUser.getId() != user.getId()) {
			return "Tên đăng nhập đã tồn tại!";
		}

		// Kiểm tra email có bị trùng với tài khoản khác không
		if (userRepository.existsByEmail(user.getEmail())) {
			User emailUser = userRepository.findById(user.getId()).orElse(null);

			if (emailUser != null && !emailUser.getEmail().equals(user.getEmail())) {
				return "Email đã được sử dụng!";
			}
		}

		existingUser.setFullName(user.getFullName());
		existingUser.setUsername(user.getUsername());
		existingUser.setEmail(user.getEmail());
		existingUser.setRole(user.getRole());

		// Chỉ đổi mật khẩu khi ADMIN nhập mật khẩu mới
		if (user.getPassword() != null && !user.getPassword().isBlank()) {
			existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
		}

		userRepository.save(existingUser);

		return "Cập nhật người dùng thành công!";
	}

	// Xóa người dùng
	public void deleteUser(int id) {
		userRepository.deleteById(id);
	}
}
