package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Order;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.OrderItem;

import com.mcgill.ecse321.backend.model.Product;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class OrderRepositoryTests {

    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private CustomerRepository customerRepo;
    @Autowired
    private OrderItemRepository orderItemRepo;
    @Autowired
    private ProductRepository productRepo;

    @AfterEach
    public void clearDatabase(){
        orderItemRepo.deleteAll();
        orderRepo.deleteAll();
        productRepo.deleteAll();
        customerRepo.deleteAll();
    }

    /** Verifies Order objects are stored
     * and retrieved accurately.
     */
    @Test
    public void testBasicStoreLoad(){
        // Dependency Object
        Customer cust = new Customer("customer@example.com", "passwd", "Jonas Doe");

        // Creating a test object
        Order order = new Order(
                LocalDateTime.of(2026, 3, 15, 12, 0),
                Date.valueOf(LocalDate.of(2026, 3, 15)),
            Order.OrderStatus.Delivered,
                cust
        );

        // Save the object
        orderRepo.save(order);
        int orderId = order.getId();

        // Load the object back from the database
        Order loadedOrder = orderRepo.findById(orderId).orElse(null);

        // Proving the object itself was saved and retrieved
        assertNotNull(loadedOrder, "Order object should be successfully read from the database");
        assertEquals(orderId, loadedOrder.getId(), "Order ID should match");
    }

    /**
     * Testing attributes are stored properly in the DB.
     */
    @Test
    public void testBasicStoreLoad_Attributes(){
        // Association
        Customer testCustomer = new Customer("customer@example.com", "passwd", "Jonas Doe");

        // Arrange the object
        Order order = new Order();
        order.setOrderDate(LocalDateTime.of(2026, 3, 15, 12, 0));
        order.setStatus(Order.OrderStatus.Delivered);
        order.setDeliveryDate(new Date(10));
        order.setCustomer(testCustomer);

        // Save to DB, then retrieve
        orderRepo.save(order);
        int orderId = order.getId();
        Order loadedOrder = orderRepo.findById(orderId).orElse(null);

        // Assert
        assertNotNull(loadedOrder, "Order object should be successfully read from the database");
        assertEquals(order.getStatus(), loadedOrder.getStatus(), "Order attribute should match");
    }

    // Test that the references are saved properly with the right attributes.
    @Test
    @Transactional
    public void testBasicStoreLoad_References(){
        Order order = new Order();
        order.setOrderDate(LocalDateTime.of(2026, 3, 15, 12, 0));
        order.setStatus(Order.OrderStatus.Delivered);
        order.setDeliveryDate(new Date(10));

        // Associations
        Customer testCustomer = new Customer("customer@example.com", "passwd", "Jonas Doe");
        customerRepo.save(testCustomer);

        Product testProduct = new Product();
        OrderItem testItem = new OrderItem(5, 5, order, testProduct);

        order.setCustomer(testCustomer);
        order.setOrderItems(new ArrayList<>(List.of(testItem)));

        // Save to DB, then retrieve
        orderRepo.save(order);
        Order loadedOrder = orderRepo.findById(order.getId()).orElse(null);

        // Assert
        assertNotNull(loadedOrder, "Order object should be successfully read from the database");
        assertEquals(testCustomer.getId(), loadedOrder.getCustomer().getId() , "Reference attributes should match");

        assertEquals(5, loadedOrder.getOrderItems().get(0).getQuantity());
    }
}
