package com.ecom.app.services;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ecom.app.models.Product;
import com.ecom.app.repos.ProductRepo;

@Service
public class ProductService {

	
	@Autowired
	private ProductRepo _productRepo;


	public List<Product> getAllProducts(){
		return _productRepo.findAll();
				
	}

	public Product getProductById(Integer id) {
		var product = _productRepo.findById(id).orElse(null);
		return product;
	}

	public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
		product.setImageName(imageFile.getOriginalFilename());
		product.setImageType(imageFile.getContentType());
		product.setImageData(imageFile.getBytes());
		return _productRepo.save(product);
	}

	public Product getProductImage(int id) {
		return _productRepo.findById(id).orElse(null);
	}

	/**
	 * Replaces the product's details with those in p. The image changes only
	 * when a new, non-empty file is sent. Returns null if no product has this id.
	 */
	public Product updateProduct(int id, Product p, MultipartFile imageFile) throws IOException {
		var existing = _productRepo.findById(id).orElse(null);
		if (existing == null) {
			return null;
		}
		existing.setName(p.getName());
		existing.setPrice(p.getPrice());
		existing.setCategory(p.getCategory());
		existing.setDescription(p.getDescription());
		existing.setBrand(p.getBrand());
		existing.setReleaseDate(p.getReleaseDate());
		existing.setQuantity(p.getQuantity());
		existing.setAvailable(p.isAvailable());
		if (imageFile != null && !imageFile.isEmpty()) {
			existing.setImageName(imageFile.getOriginalFilename());
			existing.setImageType(imageFile.getContentType());
			existing.setImageData(imageFile.getBytes());
		}
		return _productRepo.save(existing);
	}

	public List<Product> searchProducts(String keyword) {
		return _productRepo.searchProducts(keyword);
		
	}
}
