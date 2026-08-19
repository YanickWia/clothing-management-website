package com.mcgill.ecse321.backend.dto.response;

import com.mcgill.ecse321.backend.model.Order;
import com.mcgill.ecse321.backend.model.OrderItem;
import jakarta.validation.constraints.NotNull;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderResponseDto {

    private int id;
    private Integer customerID;
    private Date deliveryDate;
    private LocalDateTime orderDate;
    private Order.OrderStatus status;
    private List<OrderItemDto> orderItems;

    private OrderResponseDto(){
    }

    public OrderResponseDto(int id, Integer customerId, Date deliveryDate,
                            LocalDateTime orderDate, Order.OrderStatus status) {
        this.id = id;
        this.customerID = customerId;
        this.deliveryDate = deliveryDate;
        this.orderDate = orderDate;
        this.status = status;
        this.orderItems = new ArrayList<>();
    }

    public OrderResponseDto(@NotNull Order o){
        this.customerID = o.getCustomer().getId();
        this.id = o.getId();
        this.deliveryDate = o.getDeliveryDate();
        this.orderDate = o.getOrderDate();
        this.status = o.getStatus();
        
        this.orderItems = new ArrayList<>();
        for (OrderItem item : o.getOrderItems()) {
            String productName = item.getProduct() != null ? item.getProduct().getName() : null;
            this.orderItems.add(new OrderItemDto(
                item.getId(),
                item.getQuantity(),
                item.getPriceAtPurchase(),
                productName
            ));
        }
    }

    public Integer getCustomerID() {
        return customerID;
    }

    public void setCustomerID(Integer customerID) {
        this.customerID = customerID;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public Order.OrderStatus getStatus() {
        return status;
    }

    public void setStatus(Order.OrderStatus status) {
        this.status = status;
    }

    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems;
    }

    // Simple inner class for order items
    public static class OrderItemDto {
        private int id;
        private int quantity;
        private double priceAtPurchase;
        private String productName;

        public OrderItemDto(int id, int quantity, double priceAtPurchase, String productName) {
            this.id = id;
            this.quantity = quantity;
            this.priceAtPurchase = priceAtPurchase;
            this.productName = productName;
        }

        public int getId() {
            return id;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getPriceAtPurchase() {
            return priceAtPurchase;
        }

        public String getProductName() {
            return productName;
        }
    }
}
