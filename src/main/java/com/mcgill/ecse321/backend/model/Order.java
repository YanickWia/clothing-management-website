package com.mcgill.ecse321.backend.model;/*PLEASE DO NOT EDIT THIS CODE*/
/*This code was generated using the UMPLE 1.36.0.8108.3ce48223a modeling language!*/


import jakarta.persistence.*;
import com.mcgill.ecse321.backend.model.converters.OrderStatusConverter;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "customer_orders")
public class Order {

  public enum OrderStatus { Pending, Prepared, Delivered, Cancelled }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  private LocalDateTime orderDate;

  private Date deliveryDate;

  //------------------------
  // ASSOCIATIONS
  //------------------------
  @Convert(converter = OrderStatusConverter.class)
  private OrderStatus status;

  @ManyToOne(optional = false, cascade = CascadeType.ALL)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
  private List<OrderItem> orderItems = new ArrayList<>();

  //------------------------
  // CONSTRUCTORS
  //------------------------

  // 1. Mandatory JPA empty constructor
  public Order() {
  }

  // 2. Developer constructor (No ID, no Lists)
  public Order(LocalDateTime orderDate, Date deliveryDate, OrderStatus status, Customer customer) {
    this.orderDate = orderDate;
    this.deliveryDate = deliveryDate;
    this.status = status;
    this.customer = customer;
  }

  //------------------------
  // GETTERS AND SETTERS
  //------------------------

  public int getId() { return id; }

  public LocalDateTime getOrderDate() { return orderDate; }
  public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

  public Date getDeliveryDate() { return deliveryDate; }
  public void setDeliveryDate(Date deliveryDate) { this.deliveryDate = deliveryDate; }

  public OrderStatus getStatus() { return status; }
  public void setStatus(OrderStatus status) { this.status = status; }

  public Customer getCustomer() { return customer; }
  public void setCustomer(Customer customer) { this.customer = customer; }

  public List<OrderItem> getOrderItems() { return orderItems; }
  public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }
}