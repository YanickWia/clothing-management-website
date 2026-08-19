package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.ProductDto;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProductControllerIntegrationTests {
    
    @Autowired 
    private TestRestTemplate client;

    @Autowired
    private ManagerRepository managerRepository;
    
    private final String name = "coat";
    private final String description = "fluffly and warm";
    
    private final Double price = 150.00;
    private final int availableQuantity = 20;
    private final String size = "medium";
    private final String color = "red";
    private final String category = "outerwear";

    private int createManagerAndGetId() {
        Manager manager = new Manager(uniqueName("manager"), "password123", "Manager");
        return managerRepository.save(manager).getId();
    }

    private ProductDto createValidProduct(String customName) {
        int managerId = createManagerAndGetId();
        ProductDto request = new ProductDto(0, customName, description, price, availableQuantity, size, color, category);

        ResponseEntity<ProductDto> response =
            client.postForEntity("/api/products?requesterId=" + managerId, request, ProductDto.class);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        return response.getBody();
    }

    private String uniqueName(String prefix) {
        return prefix + System.nanoTime();
    }

    @Test
    public void testCreateValidProduct() {
        ProductDto product = createValidProduct(name);

        assertNotNull(product);
        assertEquals(name, product.getName());
        assertEquals(description, product.getDescription());
        assertEquals(price, product.getPrice());
        assertEquals(availableQuantity, product.getAvailableQuantity());
        assertEquals(size, product.getSize());
        assertEquals(color, product.getColor());
        assertEquals(category, product.getCategory());
    }


    @Test
    public void testGetProductByValidId() {

        ProductDto created = createValidProduct(uniqueName("getById"));


        ResponseEntity<ProductDto> response =
            client.getForEntity("/api/products/" + created.getId(), ProductDto.class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ProductDto product = response.getBody();
        assertNotNull(product);
    assertEquals(created.getName(), product.getName());
        assertEquals(description, product.getDescription());
        assertEquals(price, product.getPrice());
        assertEquals(availableQuantity, product.getAvailableQuantity());
        assertEquals(size, product.getSize());
        assertEquals(color, product.getColor());
        assertEquals(category, product.getCategory());
    }


    @Test
    public void testGetAllProducts() {

        ProductDto created = createValidProduct(uniqueName("getAll"));


        ResponseEntity<ProductDto[]> response =
                client.getForEntity("/api/products", ProductDto[].class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ProductDto[] products = response.getBody();
        assertNotNull(products);
        assertTrue(products.length > 0);

        boolean foundCreated = false;
        for (ProductDto product : products) {
            if (product.getId() == created.getId()) {
                foundCreated = true;
                assertEquals(created.getName(), product.getName());
                assertEquals(description, product.getDescription());
                assertEquals(price, product.getPrice());
                assertEquals(availableQuantity, product.getAvailableQuantity());
                assertEquals(size, product.getSize());
                assertEquals(color, product.getColor());
                assertEquals(category, product.getCategory());
            }
        }
        assertTrue(foundCreated);
    }


    @Test
    public void testUpdateProductValid() {

        ProductDto created = createValidProduct(uniqueName("update"));

        int managerId = createManagerAndGetId();


        ProductDto request = new ProductDto(0, created.getName(), description, price, availableQuantity, size, color, category);
        HttpEntity<ProductDto> entity = new HttpEntity<>(request);


        ResponseEntity<ProductDto> response = client.exchange(
            "/api/products/" + created.getId() + "?requesterId=" + managerId,
                HttpMethod.PUT,
                entity,
                ProductDto.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ProductDto updatedProduct = response.getBody();
        assertNotNull(updatedProduct);
        assertEquals(created.getName(), updatedProduct.getName());
        assertEquals(description, updatedProduct.getDescription());
        assertEquals(price, updatedProduct.getPrice());
        assertEquals(availableQuantity, updatedProduct.getAvailableQuantity());
        assertEquals(size, updatedProduct.getSize());
        assertEquals(color, updatedProduct.getColor());
        assertEquals(category, updatedProduct.getCategory());

    }


    @Test
    public void testDeleteProductValid() {

    ProductDto created = createValidProduct(uniqueName("delete"));

        int managerId = createManagerAndGetId();


        ResponseEntity<Void> response = client.exchange(
        "/api/products/" + created.getId() + "?requesterId=" + managerId,
                HttpMethod.DELETE,
                null,
                Void.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }


    @Test
    public void testGetProductByInvalidId() {


        ResponseEntity<String> response =
                client.getForEntity("/api/products/999", String.class);


        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    
}
