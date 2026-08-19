package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.ProductDto;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import com.mcgill.ecse321.backend.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private AuthorizationService authorizationService;

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestParam("requesterId") int requesterId,
                                                    @RequestBody ProductDto request) {
        // Only managers can create products
        authorizationService.requireManager(requesterId);
        Product product = productService.createProduct(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getAvailableQuantity(),
                request.getSize(),
                request.getColor(),
                request.getCategory()
        );
        return new ResponseEntity<>(convertToDto(product), HttpStatus.CREATED);

    }

    private ProductDto convertToDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getAvailableQuantity(),
                product.getSize(),
                product.getColor(),
                product.getCategory()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable int id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(convertToDto(product));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProduct() {
        List<ProductDto> products = productService.getAllProducts()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable int id,
                                                    @RequestParam("requesterId") int requesterId,
                                                    @RequestBody ProductDto request) {
        // Only managers can update products
        authorizationService.requireManager(requesterId);

        Product product = productService.updateProduct(id, request.getName(),
                request.getDescription(), request.getPrice(), request.getAvailableQuantity(),
                request.getSize(), request.getColor(), request.getCategory());
        return ResponseEntity.ok(convertToDto(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable int id,
                                              @RequestParam("requesterId") int requesterId) {
        // Only managers can delete products
        authorizationService.requireManager(requesterId);

        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }


}
