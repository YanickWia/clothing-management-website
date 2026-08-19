package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;

@Entity
public class CartItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  private int quantity;

  //------------------------
  // ASSOCIATIONS
  //------------------------

  // CartItems * -- 1 ShoppingCart
  @ManyToOne(optional = false)
  @JoinColumn(name = "shopping_cart_id", nullable = false)
  private ShoppingCart shoppingCart;

  // CartItems * -> 1 Product (Unidirectional)
  @ManyToOne(optional = false)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  //------------------------
  // CONSTRUCTORS
  //------------------------

  // Mandatory JPA constructor
  public CartItem() {}

  public CartItem(int quantity, ShoppingCart shoppingCart, Product product) {
    this.quantity = quantity;
    this.shoppingCart = shoppingCart;
    this.product = product;
  }

  //------------------------
  // GETTERS AND SETTERS
  //------------------------

  public int getId() { return id; }

  public int getQuantity() { return quantity; }
  public void setQuantity(int quantity) { this.quantity = quantity; }

  public ShoppingCart getShoppingCart() { return shoppingCart; }
  public void setShoppingCart(ShoppingCart shoppingCart) { this.shoppingCart = shoppingCart; }

  public Product getProduct() { return product; }
  public void setProduct(Product product) { this.product = product; }
}