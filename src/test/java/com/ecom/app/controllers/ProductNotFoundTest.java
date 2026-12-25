package com.ecom.app.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** An id that matches no product answers 404, not 200 with an empty body. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ecom-product-not-found-test")
@AutoConfigureMockMvc
class ProductNotFoundTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void missingProductAnswers404() throws Exception {
		mockMvc.perform(get("/api/products/9999")).andExpect(status().isNotFound());
	}

	@Test
	void missingProductImageAnswers404() throws Exception {
		mockMvc.perform(get("/api/products/9999/image")).andExpect(status().isNotFound());
	}

	@Test
	void seededProductWithoutImageAnswers404ForItsImage() throws Exception {
		mockMvc.perform(get("/api/products/1/image")).andExpect(status().isNotFound());
	}
}
