package com.ecom.app.controllers;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

/**
 * Runs the real app against an in-memory H2 database seeded from data.sql.
 * It gets its own database name: other test classes start their own Spring
 * context in the same JVM, and sharing "ecom" would run data.sql twice.
 * Each test rolls back, so the 10 seeded products are always there.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ecom-product-controller-test")
@AutoConfigureMockMvc
@Transactional
class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void listsAllSeededProducts() throws Exception {
		mockMvc.perform(get("/api/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(10)));
	}

	@Test
	void getsOneProductById() throws Exception {
		mockMvc.perform(get("/api/products/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Wireless Bluetooth Headphones"))
				.andExpect(jsonPath("$.brand").value("Sony"));
	}

	@Test
	void searchFindsProductsByName() throws Exception {
		mockMvc.perform(get("/api/products/search").param("keyword", "shoes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].name").value("Running Shoes"));
	}

	@Test
	void searchWithNoMatchReturnsEmptyList() throws Exception {
		mockMvc.perform(get("/api/products/search").param("keyword", "no-such-product"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void addsProductWithImageAndServesTheImage() throws Exception {
		var product = new MockMultipartFile("product", "", MediaType.APPLICATION_JSON_VALUE,
				"{\"name\":\"Test Mug\",\"price\":9.99,\"category\":\"Home\",\"brand\":\"Acme\",\"quantity\":5,\"available\":true}"
						.getBytes());
		var image = new MockMultipartFile("imageFile", "mug.png", MediaType.IMAGE_PNG_VALUE, new byte[] { 1, 2, 3 });

		MvcResult created = mockMvc.perform(multipart("/api/products").file(product).file(image))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Test Mug"))
				.andExpect(jsonPath("$.imageName").value("mug.png"))
				.andExpect(jsonPath("$.imageType").value(MediaType.IMAGE_PNG_VALUE))
				.andReturn();

		int id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(get("/api/products/{id}/image", id))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.IMAGE_PNG))
				.andExpect(content().bytes(new byte[] { 1, 2, 3 }));

		mockMvc.perform(get("/api/products"))
				.andExpect(jsonPath("$", hasSize(11)));
	}
}
