package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.*;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.OrderRepository;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.sql.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class OrderService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/New_York");

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private CustomerRepository customerRepo;

    // Performs the necessary checks to order, such as non-empty cart
    // Then places the order with the given delivery date.
    @Transactional
    public Order placeOrder(int customerID, Date deliveryDate, Integer loyaltyPointsToRedeem){
        Customer customer = customerRepo.findById(customerID)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerID));

        ShoppingCart cart = customer.getCart();
        double total = 0;
        boolean empty = true;

        for(CartItem i: cart.getCartItems()){
            int cartQuantity = i.getQuantity();
            if (cartQuantity > 0){
                empty = false;
                total += i.getProduct().getPrice() * cartQuantity;
                int available = i.getProduct().getAvailableQuantity();
                if (available < cartQuantity) {
                    throw new BusinessRuleViolationException("Not enough available stock for product " + i.getProduct().getId());
                }
            }
        }
        if (empty) {
            throw new BusinessRuleViolationException("Cart is empty, order cannot be placed.");
        }

        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        if (deliveryDate.toLocalDate().isBefore(today)) {
            throw new BusinessRuleViolationException("Delivery Date cannot be earlier than now.");
        }

        LoyaltyAccount loyaltyAccount = customer.getLoyaltyAccount();
        int pointsToRedeem = loyaltyPointsToRedeem != null ? loyaltyPointsToRedeem : 0;
        if (pointsToRedeem < 0) {
            throw new BusinessRuleViolationException("Loyalty points to redeem cannot be negative.");
        }
        if (pointsToRedeem > 0 && pointsToRedeem < 100) {
            throw new BusinessRuleViolationException("Must redeem at least 100 loyalty points.");
        }
        if (pointsToRedeem % 100 != 0) {
            throw new BusinessRuleViolationException("Loyalty points to redeem must be in increments of 100.");
        }
        if (pointsToRedeem > 0 && loyaltyAccount == null) {
            throw new BusinessRuleViolationException("Customer is not enrolled in the loyalty program.");
        }
        if (loyaltyAccount != null && pointsToRedeem > loyaltyAccount.getPoints()) {
            throw new BusinessRuleViolationException("Not enough loyalty points to redeem.");
        }

        boolean redeemPoints = pointsToRedeem >= 100;
        double discount = redeemPoints ? Math.min(total, pointsToRedeem / 10.0) : 0.0;

        Order order = new Order(
            LocalDateTime.now(),
            deliveryDate,
            Order.OrderStatus.Pending,
            customer
        );

        List<OrderItem> orderItems = new ArrayList<>(cart.getCartItems().size());

        for (CartItem i : cart.getCartItems()) {
            int quantity = i.getQuantity();
            if (quantity <= 0) {
                continue;
            }

            Product product = i.getProduct();

            int available = product.getAvailableQuantity();
            product.setAvailableQuantity(available - quantity);

            double purchasePrice = product.getPrice();
            if (redeemPoints && total > 0) {
                double itemTotal = product.getPrice() * quantity;
                double itemDiscount = discount * (itemTotal / total);
                purchasePrice = product.getPrice() - (itemDiscount / quantity);
            }

            OrderItem orderItem = new OrderItem(quantity, purchasePrice, order, product);
            orderItems.add(orderItem);

            i.setQuantity(0);
        }

        if (loyaltyAccount != null) {
            if (redeemPoints) {
                loyaltyAccount.setPoints(loyaltyAccount.getPoints() - pointsToRedeem);
            }
            double pointsTotal = Math.max(0.0, total - discount);
            loyaltyAccount.setPoints(loyaltyAccount.getPoints() + (int) pointsTotal);
        }

        order.setOrderItems(orderItems);
        return Objects.requireNonNull(orderRepo.save(order));
    }

    // Cancels the order if delivery is more than 24 hours away
    @Transactional
    public void cancelOrder(int orderId){
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == Order.OrderStatus.Delivered || order.getStatus() == Order.OrderStatus.Cancelled) {
            throw new BusinessRuleViolationException("Order cannot be cancelled once delivered or already cancelled.");
        }

        if (order.getDeliveryDate() == null) {
            throw new BusinessRuleViolationException("Order delivery date is missing.");
        }

        LocalDate delivery = order.getDeliveryDate().toLocalDate();
        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        if (!delivery.isAfter(today)) {
            throw new BusinessRuleViolationException("Order cannot be cancelled within 24 hours of delivery.");
        }

        for (OrderItem i : order.getOrderItems()) {
            if (i.getQuantity() != 0) {
                int available = i.getProduct().getAvailableQuantity();
                i.getProduct().setAvailableQuantity(available + i.getQuantity());
            }
        }

        order.setStatus(Order.OrderStatus.Cancelled);
        orderRepo.save(order);
    }

    // Retrieves the orders of a given customer
    public List<Order> getOrdersByCustomer(int customerID){
        Customer customer = customerRepo.findById(customerID)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerID));
        List<Order> orders = customer.getOrders();
        // Can be null if the customer has no orders.
        return orders != null ? orders : new ArrayList<>();
    }

    public Order getOrderById(int orderID){
        return orderRepo.findById(orderID)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderID));
    }

    // Retrieves orders by status (e.g., orders needing preparation)
    @Transactional
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepo.findByStatus(status);
    }

    // Retrieves all orders (for managers)
    @Transactional
    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    // Updates the status of an order following a simple lifecycle
    @Transactional
    public Order updateOrderStatus(int orderId, Order.OrderStatus newStatus) {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        Order.OrderStatus current = order.getStatus();

        // Only allow forward transitions in the lifecycle
        boolean validTransition =
            (current == Order.OrderStatus.Pending && newStatus == Order.OrderStatus.Prepared) ||
            (current == Order.OrderStatus.Prepared && newStatus == Order.OrderStatus.Delivered);

        if (!validTransition) {
            throw new BusinessRuleViolationException(
                "Invalid status transition from " + current + " to " + newStatus);
        }

        order.setStatus(newStatus);
        return orderRepo.save(order);
    }

}
