package com.ecom.app.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** PUT /api/products/{id} replaces a product's details, and its image when one is sent. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ecom-product-update-test")
@AutoConfigureMockMvc
@Transactional
class ProductUpdateTest {

	private static final String UPDATED = "{\"name\":\"Noise Cancelling Headphones\",\"price\":89.99,"
			+ "\"category\":\"Electronics\",\"brand\":\"Sony\",\"quantity\":40,\"available\":true}";

	@Autowired
	private MockMvc mockMvc;

	private static MockMultipartFile productPart(String json) {
		return new MockMultipartFile("product", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
	}

	@Test
	void updatesDetailsWithoutAnImage() throws Exception {
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/products/1").file(productPart(UPDATED)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Noise Cancelling Headphones"))
				.andExpect(jsonPath("$.quantity").value(40));

		mockMvc.perform(get("/api/products/1"))
				.andExpect(jsonPath("$.name").value("Noise Cancelling Headphones"))
				.andExpect(jsonPath("$.price").value(89.99));
	}

	@Test
	void replacesTheImageWhenOneIsSent() throws Exception {
		var image = new MockMultipartFile("imageFile", "new.png", MediaType.IMAGE_PNG_VALUE, new byte[] { 4, 5 });

		mockMvc.perform(multipart(HttpMethod.PUT, "/api/products/2").file(productPart(UPDATED)).file(image))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imageName").value("new.png"));

		mockMvc.perform(get("/api/products/2/image"))
				.andExpect(status().isOk())
				.andExpect(content().bytes(new byte[] { 4, 5 }));
	}

	@Test
	void missingProductAnswers404() throws Exception {
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/products/9999").file(productPart(UPDATED)))
				.andExpect(status().isNotFound());
	}
}
