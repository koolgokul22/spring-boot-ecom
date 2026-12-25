package com.ecom.app.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.ecom.app.models.Product;
import com.ecom.app.repos.ProductRepo;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepo productRepo;

	@InjectMocks
	private ProductService productService;

	@Test
	void addProductStoresImageDetails() throws Exception {
		when(productRepo.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
		var image = new MockMultipartFile("imageFile", "lamp.jpg", "image/jpeg", new byte[] { 9, 8, 7 });

		Product saved = productService.addProduct(new Product(), image);

		assertThat(saved.getImageName()).isEqualTo("lamp.jpg");
		assertThat(saved.getImageType()).isEqualTo("image/jpeg");
		assertThat(saved.getImageData()).containsExactly(9, 8, 7);
		verify(productRepo).save(saved);
	}

	@Test
	void getProductByIdReturnsNullWhenMissing() {
		when(productRepo.findById(42)).thenReturn(Optional.empty());

		assertThat(productService.getProductById(42)).isNull();
	}

	@Test
	void getProductByIdReturnsTheProduct() {
		var product = new Product();
		product.setName("Yoga Mat");
		when(productRepo.findById(7)).thenReturn(Optional.of(product));

		assertThat(productService.getProductById(7).getName()).isEqualTo("Yoga Mat");
	}

	@Test
	void searchPassesKeywordToRepository() {
		var product = new Product();
		when(productRepo.searchProducts("lamp")).thenReturn(List.of(product));

		assertThat(productService.searchProducts("lamp")).containsExactly(product);
	}
}
