
package com.example.demo.service;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Service
public class CloudinaryService {

	@Autowired
	private Cloudinary cloudinary;

	// Upload ảnh lên Cloudinary
	public Map<?, ?> uploadImage(MultipartFile file) throws IOException {

		if (file == null || file.isEmpty()) {
			return null;
		}

		Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
				ObjectUtils.asMap("folder", "BT_Spring_Framework/products"));

		return result;
	}

	// Xóa ảnh trên Cloudinary bằng publicId
	public void deleteImage(String publicId) throws IOException {

		if (publicId == null || publicId.isBlank()) {
			return;
		}

		cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
	}
}
