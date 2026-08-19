package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.CartItem;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class CartItemRepositoryTests {

  @Autowired
  private CartItemRepository cartItemRepository;

  @Autowired
  private ShoppingCartRepository shoppingCartRepository;

  @Autowired
  private ProductRepository productRepository;

  @Autowired
  private CustomerRepository customerRepository;


  @AfterEach
  public void clearDatabase() {
    customerRepository.deleteAll();
    cartItemRepository.deleteAll();
    shoppingCartRepository.deleteAll();
    productRepository.deleteAll();
  }



  @Test
  @Transactional
  public void testPersistAndLoadCartItem_Object() {
    // Arrange: Need parents first
    Product product = new Product("Item", "Desc", 10.0, 1, "S", "Red", "Cat");
    product = productRepository.save(product);
    ShoppingCart cart = new ShoppingCart();
    cart = shoppingCartRepository.save(cart);

    CartItem item = new CartItem(1, cart, product);

    // Act
    item = cartItemRepository.save(item);
    int itemId = item.getId();
    CartItem loadedItem = cartItemRepository.findById(itemId).orElse(null);

    // Assert
    assertNotNull(loadedItem);
    assertEquals(itemId, loadedItem.getId());
  }

  @Test
  @Transactional
  public void testPersistAndLoadCartItem_Attributes() {
    // Arrange
    Product product = productRepository.save(new Product("Item", "Desc", 10.0, 5, "M", "Blue", "Test"));
    ShoppingCart cart = shoppingCartRepository.save(new ShoppingCart());

    int quantity = 5;
    CartItem item = new CartItem(quantity, cart, product);

    // Act
    item = cartItemRepository.save(item);
    CartItem loadedItem = cartItemRepository.findById(item.getId()).orElse(null);

    // Assert
    assertNotNull(loadedItem);
    assertEquals(quantity, loadedItem.getQuantity());
  }


  @Test
  @Transactional
  public void testPersistAndLoadCartItem_References() {
    // Arrange
    Product product = new Product("Jordan Shoes", "Basketball shoes", 200.0, 5, "11", "Red", "Shoes");
    product = productRepository.save(product);

    ShoppingCart cart = new ShoppingCart();
    cart = shoppingCartRepository.save(cart);

    CartItem item = new CartItem(1, cart, product);

    // Act
    item = cartItemRepository.save(item);
    CartItem loadedItem = cartItemRepository.findById(item.getId()).orElse(null);

    // Assert
    assertNotNull(loadedItem);

    // Check References to Product
    assertNotNull(loadedItem.getProduct());
    assertEquals("Jordan Shoes", loadedItem.getProduct().getName());

    // Check Reference back to ShoppingCart
    assertNotNull(loadedItem.getShoppingCart());
    assertEquals(cart.getId(), loadedItem.getShoppingCart().getId());
  }


}
