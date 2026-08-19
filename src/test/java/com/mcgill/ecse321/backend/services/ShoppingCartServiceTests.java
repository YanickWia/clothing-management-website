package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.CartItem;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.ProductRepository;
import com.mcgill.ecse321.backend.repository.ShoppingCartRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ShoppingCartService.class)
public class ShoppingCartServiceTests {

  @MockBean
  private CustomerRepository customerRepository;

  @MockBean
  private ProductRepository productRepository;

  @MockBean
  private ShoppingCartRepository shoppingCartRepository;

  @Autowired
  private ShoppingCartService shoppingCartService;

  @Test
  public void testGetCartByCustomerId_Success() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

    ShoppingCart foundCart = shoppingCartService.getCartByCustomerId(1);

    assertSame(cart, foundCart);
  }

  @Test
  public void testGetCartByCustomerId_CustomerNotFound() {
    when(customerRepository.findById(1)).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
        () -> shoppingCartService.getCartByCustomerId(1));

    assertEquals("Customer not found with id: 1", exception.getMessage());
  }

  @Test
  public void testGetCartByCustomerId_CartNotFound() {
    Customer customer = new Customer("email@test.com", "password", "Name");

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
        () -> shoppingCartService.getCartByCustomerId(1));

    assertEquals("Shopping cart not found for customer with id: 1", exception.getMessage());
  }

  @Test
  public void testAddItemToCart_InvalidQuantity() {
    BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
        () -> shoppingCartService.addItemToCart(1, 2, 0));

    assertEquals("Quantity must be greater than 0", exception.getMessage());
    verify(customerRepository, never()).findById(any());
  }

  @Test
  public void testAddItemToCart_ProductNotFound() {
    Customer customer = new Customer("email@test.com", "password", "Name");

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(productRepository.findById(2)).thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
        () -> shoppingCartService.addItemToCart(1, 2, 3));

    assertEquals("Product not found with id: 2", exception.getMessage());
  }

  @Test
  public void testAddItemToCart_CreatesCartIfMissing() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    Product product = createProductWithId(2, 10);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(productRepository.findById(2)).thenReturn(Optional.of(product));
    when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.addItemToCart(1, 2, 3);

    assertSame(customer.getCart(), savedCart);
    assertEquals(1, savedCart.getCartItems().size());
    assertEquals(3, savedCart.getCartItems().getFirst().getQuantity());
    verify(customerRepository).save(customer);
  }

  @Test
  public void testAddItemToCart_AddsNewItem() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(productRepository.findById(2)).thenReturn(Optional.of(product));
    when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.addItemToCart(1, 2, 3);

    assertEquals(1, savedCart.getCartItems().size());
    assertEquals(3, savedCart.getCartItems().getFirst().getQuantity());
    assertSame(product, savedCart.getCartItems().getFirst().getProduct());
  }

  @Test
  public void testAddItemToCart_MergesExistingItem() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);
    cart.getCartItems().add(new CartItem(2, cart, product));

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(productRepository.findById(2)).thenReturn(Optional.of(product));
    when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.addItemToCart(1, 2, 3);

    assertEquals(1, savedCart.getCartItems().size());
    assertEquals(5, savedCart.getCartItems().getFirst().getQuantity());
  }

  @Test
  public void testAddItemToCart_ExceedsStock() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 4);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(productRepository.findById(2)).thenReturn(Optional.of(product));

    BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
        () -> shoppingCartService.addItemToCart(1, 2, 5));

    assertEquals("Requested quantity exceeds available stock", exception.getMessage());
    verify(customerRepository, never()).save(any(Customer.class));
  }

  @Test
  public void testRemoveItemFromCart_Success() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);
    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(shoppingCartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.removeItemFromCart(1, item.getId());

    assertSame(cart, savedCart);
    assertEquals(0, savedCart.getCartItems().size());
    verify(shoppingCartRepository).save(cart);
  }

  @Test
  public void testRemoveItemFromCart_ItemNotFound() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
        () -> shoppingCartService.removeItemFromCart(1, 99));

    assertEquals("Cart item not found with id: 99", exception.getMessage());
  }

  @Test
  public void testClearCart_Success() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);
    cart.getCartItems().add(new CartItem(2, cart, product));
    cart.getCartItems().add(new CartItem(1, cart, product));

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(shoppingCartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.clearCart(1);

    assertEquals(0, savedCart.getCartItems().size());
    verify(shoppingCartRepository).save(cart);
  }

  @Test
  public void testUpdateItemQuantity_Success() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);
    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(shoppingCartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.updateItemQuantity(1, item.getId(), 5);

    assertSame(cart, savedCart);
    assertEquals(1, savedCart.getCartItems().size());
    assertEquals(5, savedCart.getCartItems().getFirst().getQuantity());
    verify(shoppingCartRepository).save(cart);
  }

  @Test
  public void testUpdateItemQuantity_RemoveOnZero() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 10);
    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
    when(shoppingCartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ShoppingCart savedCart = shoppingCartService.updateItemQuantity(1, item.getId(), 0);

    assertSame(cart, savedCart);
    assertTrue(savedCart.getCartItems().isEmpty());
    verify(shoppingCartRepository).save(cart);
  }

  @Test
  public void testUpdateItemQuantity_ExceedsStock() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    Product product = createProductWithId(2, 4);
    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

    BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
        () -> shoppingCartService.updateItemQuantity(1, item.getId(), 5));

    assertEquals("Requested quantity exceeds available stock", exception.getMessage());
    verify(shoppingCartRepository, never()).save(any(ShoppingCart.class));
  }

  @Test
  public void testUpdateItemQuantity_NegativeQuantity() {
    BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
        () -> shoppingCartService.updateItemQuantity(1, 2, -1));

    assertEquals("Quantity must be 0 or greater", exception.getMessage());
    verify(customerRepository, never()).findById(any());
  }

  @Test
  public void testUpdateItemQuantity_ItemNotFound() {
    Customer customer = new Customer("email@test.com", "password", "Name");
    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);

    when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
        () -> shoppingCartService.updateItemQuantity(1, 99, 2));

    assertEquals("Cart item not found with id: 99", exception.getMessage());
  }

  private Product createProductWithId(int id, int availableQuantity) {
    Product product = new Product("Shirt", "Cotton shirt", 20.0, availableQuantity, "M", "Blue", "Top");
    ReflectionTestUtils.setField(product, "id", id);
    return product;
  }

  //create more test products for front end testing yw

  private Product createProductWithId(int id, int availableQuantity, String name) {
    Product product = new Product(name, "Pants", 35.99, availableQuantity, "L", "Back", "Bottom");
    ReflectionTestUtils.setField(product, "id", id);
    return product;
  }


}
