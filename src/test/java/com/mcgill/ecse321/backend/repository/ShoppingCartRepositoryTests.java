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
public class ShoppingCartRepositoryTests {


  @Autowired
  private ShoppingCartRepository shoppingCartRepository;

  @Autowired
  private CartItemRepository cartItemRepository;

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
  public void testPersistAndLoadShoppingCart_Object() {
    ShoppingCart cart = new ShoppingCart();

    cart = shoppingCartRepository.save(cart);
    int cartId = cart.getId();
    ShoppingCart loadedCart = shoppingCartRepository.findById(cartId).orElse(null);

    assertNotNull(loadedCart, "ShoppingCart object should be successfully read from the database");
    assertEquals(cartId, loadedCart.getId(), "ShoppingCart ID should match");
  }


  @Test
  @Transactional // ADD THIS: Keeps the session open so Lazy loading works!
  public void testPersistAndLoadShoppingCart_References() {
    // 1. Arrange
    Product product = new Product("Blue jeans", "Jeans that are blue", 24.99, 10, "L", "Blue", "Pants");
    product = productRepository.save(product);

    ShoppingCart cart = new ShoppingCart();
    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    // 2. Act
    cart = shoppingCartRepository.save(cart);
    int cartId = cart.getId();

    // 3. Assert
    ShoppingCart loadedCart = shoppingCartRepository.findById(cartId).orElse(null);
    assertNotNull(loadedCart);


    CartItem loadedItem = loadedCart.getCartItems().get(0);

    // This line used to fail, but @Transactional keeps the "Session" alive
    assertNotNull(loadedCart.getCartItems());
    assertEquals(1, loadedCart.getCartItems().size());
    assertEquals("Blue jeans", loadedItem.getProduct().getName());
  }




}
