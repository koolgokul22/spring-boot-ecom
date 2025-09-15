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
		product.setImageName(imageFile.getContentType());
		product.setImageType(imageFile.getContentType());
		product.setImageData(imageFile.getBytes());
		return _productRepo.save(product);
	}

	public Product getProductImage(int id) {
		return _productRepo.findById(id).orElse(new Product());
	}

	public Product updateProduct(int id, Product p, MultipartFile imageFile) {
		//todo
		return new Product();
		
	}

	public List<Product> searchProducts(String keyword) {
		return _productRepo.searchProducts(keyword);
		
	}
}
