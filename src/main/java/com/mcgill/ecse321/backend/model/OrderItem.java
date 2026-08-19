package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem
{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;
  
  private int quantity;
  private double priceAtPurchase;

  //------------------------
  // ASSOCIATIONS
  //------------------------

  @ManyToOne(optional = false, cascade = {CascadeType.REFRESH, CascadeType.PERSIST, CascadeType.MERGE})
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @ManyToOne(optional = false, cascade = CascadeType.ALL)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  //------------------------
  // CONSTRUCTORS
  //------------------------

  public OrderItem() {}

  public OrderItem(int aQuantity, double aPriceAtPurchase, Order aOrder, Product aProduct)
  {
    quantity = aQuantity;
    priceAtPurchase = aPriceAtPurchase;
    order = aOrder;
    product = aProduct;
  }

  //------------------------
  // GETTERS AND SETTERS
  //------------------------

  public int getQuantity() { return quantity; }
  public void setQuantity(int aQuantity) { this.quantity = aQuantity; }

  public double getPriceAtPurchase() { return priceAtPurchase; }
  public void setPriceAtPurchase(double aPriceAtPurchase) { this.priceAtPurchase = aPriceAtPurchase; }

  public Order getOrder() { return order; }
  public void setOrder(Order aOrder) { this.order = aOrder; }

  public Product getProduct() { return product; }
  public void setProduct(Product aProduct) { this.product = aProduct; }

  public int getId() { return id; }
  
}