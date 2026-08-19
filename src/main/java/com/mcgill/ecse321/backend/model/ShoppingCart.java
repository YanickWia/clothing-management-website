package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ShoppingCart {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  //------------------------
  // ASSOCIATIONS
  //------------------------

  // ShoppingCart 1 -- * CartItems.
  // "mappedBy" essentially is referring to the "shoppingCart" variable in CartItem.
  @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CartItem> cartItems = new ArrayList<>();

  //------------------------
  // CONSTRUCTORS
  //------------------------

  // Mandatory JPA empty constructor
  public ShoppingCart() {
  }

  //------------------------
  // GETTERS AND SETTERS
  //------------------------

  public int getId() { return id; }

  public List<CartItem> getCartItems() { return cartItems; }
  public void setCartItems(List<CartItem> cartItems) { this.cartItems = cartItems; }

}