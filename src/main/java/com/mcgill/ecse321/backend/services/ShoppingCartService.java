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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShoppingCartService {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private ProductRepository productRepository;

  @Autowired
  private ShoppingCartRepository shoppingCartRepository;

  @Transactional(readOnly = true)
  public ShoppingCart getCartByCustomerId(int customerId) {
    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

    ShoppingCart cart = customer.getCart();
    if (cart == null) {
      throw new ResourceNotFoundException("Shopping cart not found for customer with id: " + customerId);
    }

    return cart;
  }

  @Transactional
  public ShoppingCart addItemToCart(int customerId, int productId, int quantity) {
    if (quantity <= 0) {
      throw new BusinessRuleViolationException("Quantity must be greater than 0");
    }

    Customer customer = customerRepository.findById(customerId)
      .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

    Product product = productRepository.findById(productId)
      .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

    ShoppingCart cart = customer.getCart();
    if (cart == null) {
      cart = new ShoppingCart();
      customer.setCart(cart);
    }

    CartItem existingItem = null;
    for (CartItem item : cart.getCartItems()) {
      if (item.getProduct().getId() == productId) {
        existingItem = item;
        break;
      }
    }

    int newQuantity = quantity;
    if (existingItem != null) {
      newQuantity += existingItem.getQuantity();
    }

    if (newQuantity > product.getAvailableQuantity()) {
      throw new BusinessRuleViolationException("Requested quantity exceeds available stock");
    }

    if (existingItem != null) {
      existingItem.setQuantity(newQuantity);
    } else {
      CartItem cartItem = new CartItem(quantity, cart, product);
      cart.getCartItems().add(cartItem);
    }

    customerRepository.save(customer);
    return customer.getCart();
  }

  @Transactional
  public ShoppingCart removeItemFromCart(int customerId, int itemId) {
    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

    ShoppingCart cart = customer.getCart();
    if (cart == null) {
      throw new ResourceNotFoundException("Shopping cart not found for customer with id: " + customerId);
    }

    CartItem itemToRemove = null;
    for (CartItem item : cart.getCartItems()) {
      if (item.getId() == itemId) {
        itemToRemove = item;
        break;
      }
    }

    if (itemToRemove == null) {
      throw new ResourceNotFoundException("Cart item not found with id: " + itemId);
    }

    cart.getCartItems().remove(itemToRemove);
    shoppingCartRepository.save(cart);
    return cart;
  }

  @Transactional
  public ShoppingCart updateItemQuantity(int customerId, int itemId, int quantity) {
    if (quantity < 0) {
      throw new BusinessRuleViolationException("Quantity must be 0 or greater");
    }

    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

    ShoppingCart cart = customer.getCart();
    if (cart == null) {
      throw new ResourceNotFoundException("Shopping cart not found for customer with id: " + customerId);
    }

    CartItem existingItem = null;
    for (CartItem item : cart.getCartItems()) {
      if (item.getId() == itemId) {
        existingItem = item;
        break;
      }
    }

    if (existingItem == null) {
      throw new ResourceNotFoundException("Cart item not found with id: " + itemId);
    }

    if (quantity == 0) {
      cart.getCartItems().remove(existingItem);
      shoppingCartRepository.save(cart);
      return cart;
    }

    Product product = existingItem.getProduct();
    if (quantity > product.getAvailableQuantity()) {
      throw new BusinessRuleViolationException("Requested quantity exceeds available stock");
    }

    existingItem.setQuantity(quantity);
    shoppingCartRepository.save(cart);
    return cart;
  }

  @Transactional
  public ShoppingCart clearCart(int customerId) {
    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

    ShoppingCart cart = customer.getCart();
    if (cart == null) {
      throw new ResourceNotFoundException("Shopping cart not found for customer with id: " + customerId);
    }

    cart.getCartItems().clear();
    shoppingCartRepository.save(cart);
    return cart;
  }
}
