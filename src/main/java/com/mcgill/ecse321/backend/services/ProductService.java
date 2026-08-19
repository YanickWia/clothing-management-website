package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.repository.CartItemRepository;
import com.mcgill.ecse321.backend.repository.OrderItemRepository;
import com.mcgill.ecse321.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Transactional
    public Product createProduct(String name, String description, double price, int availableQuantity,
                                 String size, String color, String category) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Name cannot be empty");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Description cannot be empty");
        }

        if (price <= 0) {
            throw new BusinessRuleViolationException("Price must be a positive number");
        }

        if (availableQuantity < 0) {
            throw new BusinessRuleViolationException("Available quantity cannot be negative");
        }

        if (size == null || size.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Size cannot be empty");
        }
        if (color == null || color.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Color cannot be empty");
        }

        if(category == null || category.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Category cannot be empty");
        }

        Product product = new Product(name, description, price, availableQuantity, size, color, category);
        productRepository.save(product);
        return product;

    }

    @Transactional
    public Product getProductById(int id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Transactional
    public List<Product> getAllProducts() {
        return (List<Product>) productRepository.findAll();
    }

    @Transactional
    public Product updateProduct(int id, String name, String description, double price, int availableQuantity,
                                 String size, String color, String category) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found by id: " + id));
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Name cannot be empty");
        }

        if (description == null || description.trim().isEmpty()) {
              throw new BusinessRuleViolationException("Description cannot be empty");
        }

        if (price <= 0) {
            throw new BusinessRuleViolationException("Price must be a positive number");
        }

        if (availableQuantity < 0) {
            throw new BusinessRuleViolationException("Available quantity cannot be negative");
        }

        if (size == null || size.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Size cannot be empty");
        }

        if (color == null || color.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Color cannot be empty");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Category cannot be empty");
        }

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setAvailableQuantity(availableQuantity);
        product.setSize(size);
        product.setColor(color);
        product.setCategory(category);

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(int id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        
        // Check if this product is part of any existing orders
        if (!orderItemRepository.findByProductId(id).isEmpty()) {
            throw new BusinessRuleViolationException(
                "Cannot delete product with id " + id + ". This product is part of existing orders and cannot be removed to preserve order history."
            );
        }
        
        // Check if this product is in any active shopping carts
        if (!cartItemRepository.findByProductId(id).isEmpty()) {
            throw new BusinessRuleViolationException(
                "Cannot delete product with id " + id + ". This product is currently in shopping carts. Please ask customers to remove it from their carts before deletion."
            );
        }
        
        try {
            productRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleViolationException(
                "Cannot delete product with id " + id + ". This product is referenced by existing orders and cannot be removed to preserve order history."
            );
        }
    }
}
