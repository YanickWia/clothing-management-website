package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer extends Account {

  //------------------------
  // ASSOCIATIONS
  //------------------------

  // Customer "1" -> "1" Address
  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "address_id") // Creates a foreign key column for an address in the Customer table
  private Address address;

  // Customer "1" -> "1" ShoppingCart
  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "cart_id")
  private ShoppingCart cart;

  // Customer "1" -> "0..1" LoyaltyAccount
  @OneToOne(cascade = {CascadeType.REFRESH, CascadeType.PERSIST, CascadeType.MERGE})
  @JoinColumn(name = "loyalty_account_id") // Can be null if they don't have an account
  private LoyaltyAccount loyaltyAccount;

  // Customer "1" -- "*" Order
  @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
  private List<Order> orders = new ArrayList<>(); // Initialize to avoid NullPointerExceptions

  //------------------------
  // CONSTRUCTORS
  //------------------------

  // Mandatory JPA empty constructor, just calling the super class
  public Customer() {
    super();
  }

  // Developer constructor (Passes standard info up to the Account parent class)
  public Customer(String email, String password, String name) {
    // Should include address and cart
    super(email, password, name);
  }

  //------------------------
  // GETTERS AND SETTERS
  //------------------------

  public Address getAddress() {
    return address;
  }

  public void setAddress(Address address) {
    this.address = address;
  }

  public ShoppingCart getCart() {
    return cart;
  }

  public void setCart(ShoppingCart cart) {
    this.cart = cart;
  }

  public LoyaltyAccount getLoyaltyAccount() {
    return loyaltyAccount;
  }

  public void setLoyaltyAccount(LoyaltyAccount loyaltyAccount) {
    this.loyaltyAccount = loyaltyAccount;
  }

  public List<Order> getOrders() {
    return orders;
  }

  public void setOrders(List<Order> orders) {
    this.orders = orders;
  }

}