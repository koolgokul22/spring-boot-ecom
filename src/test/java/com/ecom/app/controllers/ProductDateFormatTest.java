package com.ecom.app.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** releaseDate is read and written as day-month-year, with the month (MM), not minutes (mm). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ecom-product-date-test")
@AutoConfigureMockMvc
@Transactional
class ProductDateFormatTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void seededDateShowsTheMonth() throws Exception {
		// data.sql seeds product 1 with 2024-01-15
		mockMvc.perform(get("/api/products/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.releaseDate").value("15-01-2024"));
	}

	@Test
	void dateSentByTheClientIsKept() throws Exception {
		var product = new MockMultipartFile("product", "", MediaType.APPLICATION_JSON_VALUE,
				"{\"name\":\"Desk Lamp\",\"price\":19.5,\"releaseDate\":\"05-03-2025\"}".getBytes());
		var image = new MockMultipartFile("imageFile", "lamp.png", MediaType.IMAGE_PNG_VALUE, new byte[] { 1 });

		mockMvc.perform(multipart("/api/products").file(product).file(image))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.releaseDate").value("05-03-2025"));
	}
}
