package com.ecom.app.models;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Entity
public class Product {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	private String name;
	private BigDecimal price;
	private String category;
	private String description;
	private String brand;
	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate releaseDate;
	private int quantity;
	private boolean available;
	
	private String imageName;
	private String imageType;
	@Lob
	private byte[] imageData;
	
}
