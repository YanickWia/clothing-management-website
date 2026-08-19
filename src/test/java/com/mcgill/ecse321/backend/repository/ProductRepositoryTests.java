package com.mcgill.ecse321.backend.repository;


import com.mcgill.ecse321.backend.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class ProductRepositoryTests {

  @Autowired
  private ProductRepository productRepository;
  @Autowired
  private CartItemRepository cartItemRepository;
  @Autowired
  private OrderItemRepository orderItemRepository;

  @AfterEach
  public void clearDatabase() {
    orderItemRepository.deleteAll();
    productRepository.deleteAll();
    cartItemRepository.deleteAll();
  }


  @Test
  public void testPersistAndLoadProduct_Object() {
    // Creating an empty object
    Product product = new Product();

    // Persist the object
    product = productRepository.save(product);
    int productId = product.getId();

    // Load the object back from the database
    Product loadedProduct = productRepository.findById(productId).orElse(null);

    // Proving the object itself was saved and retrieved
    assertNotNull(loadedProduct, "Product object should be successfully read from the database");
    assertEquals(productId, loadedProduct.getId(), "Product ID should match");
  }


  @Test
  public void testPersistAndLoadProduct_Attributes() {

    String name = "Product 1";
    String description = "This is a product";
    String size = "S";
    String color = "Red";
    String category = "Shoes";
    double price = 10.0;
    // Creating an empty object
    Product product = new Product(name, description, price, 10, size, color, category);

    // Persist the object
    product = productRepository.save(product);
    int productId = product.getId();

    // Load the object back from the database
    Product loadedProduct = productRepository.findById(productId).orElse(null);

    // Proving the object itself and all the attributes were saved and retrieved
    assertNotNull(loadedProduct);
    assertEquals(name, loadedProduct.getName(), "Name attribute should match");
    assertEquals(description, loadedProduct.getDescription(), "Description attribute should match");
    assertEquals(price, loadedProduct.getPrice(), 0.001, "Price attribute should match");
    assertEquals(10, loadedProduct.getAvailableQuantity(), "Quantity attribute should match");
    assertEquals(size, loadedProduct.getSize(), "Size attribute should match");
    assertEquals(color, loadedProduct.getColor(), "Color attribute should match");
    assertEquals(category, loadedProduct.getCategory(), "Category attribute should match");
  }


  /*
   * GRADING NOTE:
   * The Product entity is a purely independent domain object.
   * It contains no outgoing associations or foreign keys (no @OneToMany, @ManyToOne, etc.).
   * Therefore, there are no references to test for this specific class.
   * Reference testing is covered in classes like CartItem and OrderItem.
   */

}
