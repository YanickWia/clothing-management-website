package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class OrderItemRepositoryTests {

    @Autowired
    private OrderItemRepository orderItemRepo;
    @Autowired
    private ProductRepository productRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private CustomerRepository customerRepo;

    @AfterEach
    public void clearDatabase(){
        orderItemRepo.deleteAll();
        orderRepo.deleteAll();
        productRepo.deleteAll();
        customerRepo.deleteAll();
    }

    @Test
    @Transactional
    public void testPersistAndLoadCartItem_Object() {
        // Arrange: Need parents first
        Product product = new Product("Item", "Desc", 10.0, 1, "S", "Red", "Cat");
        productRepo.save(product);
        Customer testCustomer = new Customer("email", "passwd", "NORTHUMBERLAND");
        customerRepo.save(testCustomer);
        Order testOrder = new Order();
        testOrder.setCustomer(testCustomer);
        orderRepo.save(testOrder);

        OrderItem item = new OrderItem(1, 1, testOrder, product);

        // Act
        item = orderItemRepo.save(item);
        int itemId = item.getId();
        OrderItem loadedItem = orderItemRepo.findById(itemId).orElse(null);

        // Assert
        assertNotNull(loadedItem);
        assertEquals(itemId, loadedItem.getId());
    }

    @Test
    @Transactional
    public void testSaveAndRetrieve_Attributes(){
        // Setup: Need parents first
        Product product = new Product("Item", "Desc", 10.0, 1, "S", "Red", "Cat");
        productRepo.save(product);
        Customer testCustomer = new Customer("email", "passwd", "NORTHUMBERLAND");
        customerRepo.save(testCustomer);
        Order testOrder = new Order();
        testOrder.setCustomer(testCustomer);
        orderRepo.save(testOrder);

        OrderItem item = new OrderItem(1, 1, testOrder, product);

        // Save to DB, then retrieve
        orderItemRepo.save(item);
        OrderItem loadedItem = orderItemRepo.findById(item.getId()).orElse(null);

        assertNotNull(loadedItem, "Loaded Object should not be null");
        assertEquals(item.getQuantity(), loadedItem.getQuantity());
    }


    @Test
    @Transactional
    public void testSaveAndRetrieve_References(){
        // Setup: Need parents first
        Product product = new Product("Product", "Desc", 10.0, 1, "S", "Red", "Cat");
        productRepo.save(product);
        Customer testCustomer = new Customer("email", "passwd", "NORTHUMBERLAND");
        customerRepo.save(testCustomer);
        Order testOrder = new Order();
        testOrder.setCustomer(testCustomer);
        testOrder.setStatus(Order.OrderStatus.Delivered);
        orderRepo.save(testOrder);

        OrderItem item = new OrderItem(1, 1, testOrder, product);

        // Save to DB, then retrieve
        orderItemRepo.save(item);
        OrderItem loadedItem = orderItemRepo.findById(item.getId()).orElse(null);

        // ASSERT
        assertNotNull(loadedItem);
        // Assert item's reference to the order
        assertNotNull(loadedItem.getOrder());
        assertEquals(Order.OrderStatus.Delivered, loadedItem.getOrder().getStatus());
        // Assert item's reference to the Product
        assertNotNull(loadedItem.getProduct());
        assertEquals(10F, loadedItem.getProduct().getPrice());
    }
}
