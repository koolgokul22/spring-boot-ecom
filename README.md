# Spring Boot Product Catalog API

**A REST API for an e-commerce product catalog built with Spring Boot 3, Java 21 and Spring Data JPA: list, search and add products, with image upload and retrieval.**

[![CI](https://github.com/koolgokul22/spring-boot-ecom/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/koolgokul22/spring-boot-ecom/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![H2](https://img.shields.io/badge/H2_Database-0000BB)

## Features

- List all products and fetch one by ID
- Keyword search across products with a custom JPA query
- Add a product together with its image (multipart upload); images are stored in the database
- Serve a product's image with the right content type
- Sample catalog seeded on startup from `data.sql`
- In-memory H2 database, so it runs with no setup

## Architecture

```mermaid
flowchart LR
    C["Client"] --> CT["ProductController<br/>/api/products"]
    CT --> S["ProductService"]
    S --> R["ProductRepo<br/>Spring Data JPA"]
    R --> DB[("H2 in-memory<br/>seeded by data.sql")]
```

## API

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Get one product |
| `GET` | `/api/products/search?keyword=...` | Search products |
| `POST` | `/api/products` | Add a product (multipart: `product` JSON + `imageFile`) |
| `GET` | `/api/products/{id}/image` | Get a product's image |
| `PUT` | `/api/products/{id}` | Update a product (multipart: `product` JSON, optional `imageFile`) |

## Getting started

**Prerequisites:** Java 21. Maven is included through the wrapper.

```bash
git clone https://github.com/koolgokul22/spring-boot-ecom.git
cd spring-boot-ecom
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

The API runs on `http://localhost:8080`.

## Tests

```bash
./mvnw test                     # Windows: mvnw.cmd test
```

MockMvc tests run the real API against the seeded H2 database, and Mockito tests cover `ProductService`. GitHub Actions runs them on every push and pull request.

## Project structure

```
src/main/java/com/ecom/app/
  controllers/   REST endpoints
  services/      business logic
  repos/         Spring Data JPA repository
  models/        Product entity (Lombok)
src/main/resources/
  application.properties
  data.sql       sample products
```

## Roadmap

- Add a delete endpoint
- Validation and global exception handling with `@ControllerAdvice`
- Switch to PostgreSQL or MySQL with profiles
- OpenAPI docs with springdoc
