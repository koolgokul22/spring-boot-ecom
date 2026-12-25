package com.ecom.app.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ecom.app.models.Product;
import com.ecom.app.services.ProductService;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

	@Autowired
	private ProductService _productService;

	@GetMapping("/products")
	public ResponseEntity<List<Product>> getAllProducts() {
		var product = _productService.getAllProducts();
		if (product != null) {
			return new ResponseEntity<>(product, HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);

	}

	@GetMapping("/products/{id}")
	public ResponseEntity<Product> getProductById(@PathVariable("id") int id) {
		var product = _productService.getProductById(id);
		if (product == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		return new ResponseEntity<>(product, HttpStatus.OK);
	}

	@PostMapping("/products")
	public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile imageFile) {
		try {

			var res = new ResponseEntity<Product>(_productService.addProduct(product, imageFile), HttpStatus.CREATED);
			return res;
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	@GetMapping("/products/{id}/image")
	public ResponseEntity<byte[]> getProductImage(@PathVariable int id) {
		var product = _productService.getProductImage(id);
		if (product == null || product.getImageData() == null || product.getImageType() == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		byte[] imageData = product.getImageData();

		return ResponseEntity.ok().contentType(MediaType.valueOf(product.getImageType())).body(imageData);
	}

	@PutMapping("/products/{id}")
	public ResponseEntity<?> updateProduct(@PathVariable int id, @RequestPart Product product,
			@RequestPart(required = false) MultipartFile imageFile) {
		try {
			var updated = _productService.updateProduct(id, product, imageFile);
			if (updated == null) {
				return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
			}
			return new ResponseEntity<>(updated, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@GetMapping("/products/search")
	public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){
		List<Product> products = _productService.searchProducts(keyword);
		return ResponseEntity.ok(products);
	}
}
