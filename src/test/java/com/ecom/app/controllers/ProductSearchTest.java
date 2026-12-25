package com.ecom.app.controllers;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Search should match product names whatever the case of the keyword. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ecom-product-search-test")
@AutoConfigureMockMvc
class ProductSearchTest {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "shoes", "Shoes", "SHOES", "Running Shoes" })
	void matchesNameInAnyCase(String keyword) throws Exception {
		mockMvc.perform(get("/api/products/search").param("keyword", keyword))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].name").value("Running Shoes"));
	}
}
