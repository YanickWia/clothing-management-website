package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.*;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepo;

    @InjectMocks
    private OrderService service;

    private static final int CUSTOMER_ID = 1;

    private Customer createCustomerWithCart(Product product, int quantity) {
        ShoppingCart cart = new ShoppingCart();
        CartItem cartItem = new CartItem(quantity, cart, product);
        cart.setCartItems(new ArrayList<>(List.of(cartItem)));

        Customer customer = new Customer("customer@mail.com", "password123", "Hamza");
        customer.setCart(cart);
        return customer;
    }

    private Product createProduct(double price, int availableQuantity) {
        Product product = new Product();
        product.setName("Toy");
        product.setPrice(price);
        product.setAvailableQuantity(availableQuantity);
        return product;
    }


    @Test
    public void testCreateValidOrderNoLoyaltyAccount() {
        Date deliveryDate = Date.valueOf(LocalDate.now().plusDays(2));

        Product product = createProduct(15.0, 5);
        Customer customer = createCustomerWithCart(product, 2);

        when(customerRepo.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = service.placeOrder(CUSTOMER_ID, deliveryDate, null);

        assertNotNull(createdOrder);
        assertEquals(Order.OrderStatus.Pending, createdOrder.getStatus());
        assertEquals(deliveryDate, createdOrder.getDeliveryDate());
        assertEquals(1, createdOrder.getOrderItems().size());
        assertEquals(3, product.getAvailableQuantity());
        assertEquals(0, customer.getCart().getCartItems().getFirst().getQuantity());

        verify(customerRepo, times(1)).findById(CUSTOMER_ID);
        verify(orderRepository, times(1)).save(any(Order.class));
    }


    @Test
    public void testCreateValidOrderWithNoRedeem() {
        Date deliveryDate = Date.valueOf(LocalDate.now().plusDays(2));

        Product product = createProduct(15.0, 5);
        Customer customer = createCustomerWithCart(product, 2);
        LoyaltyAccount loyaltyAccount = new LoyaltyAccount();
        loyaltyAccount.setPoints(50);
        customer.setLoyaltyAccount(loyaltyAccount);

        when(customerRepo.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = service.placeOrder(CUSTOMER_ID, deliveryDate, null);

        assertNotNull(createdOrder);
        assertEquals(Order.OrderStatus.Pending, createdOrder.getStatus());
        assertEquals(deliveryDate, createdOrder.getDeliveryDate());
        assertEquals(1, createdOrder.getOrderItems().size());

        OrderItem oi = createdOrder.getOrderItems().getFirst();
        assertEquals(2, oi.getQuantity());
        assertEquals(15.0, oi.getPriceAtPurchase(), 0.001);

        assertEquals(3, product.getAvailableQuantity());
        assertEquals(0, customer.getCart().getCartItems().getFirst().getQuantity());

        assertEquals(80, customer.getLoyaltyAccount().getPoints());

        verify(customerRepo, times(1)).findById(CUSTOMER_ID);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    public void testCreateValidOrderWithRedeem() {
        Date deliveryDate = Date.valueOf(LocalDate.now().plusDays(2));

        Product product = createProduct(20.0, 10);
        Customer customer = createCustomerWithCart(product, 1);
        LoyaltyAccount loyaltyAccount = new LoyaltyAccount();
        loyaltyAccount.setPoints(150);
        customer.setLoyaltyAccount(loyaltyAccount);

        when(customerRepo.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = service.placeOrder(CUSTOMER_ID, deliveryDate, 100);

        assertNotNull(createdOrder);
        assertEquals(1, createdOrder.getOrderItems().size());
        assertEquals(10.0, createdOrder.getOrderItems().getFirst().getPriceAtPurchase(), 0.001);
        assertEquals(60, customer.getLoyaltyAccount().getPoints());
    }

    @Test
    public void testCreateOrderWithPastDeliveryDateThrows() {
        Date deliveryDate = Date.valueOf(LocalDate.now().minusDays(1));
        Product product = createProduct(15.0, 5);
        Customer customer = createCustomerWithCart(product, 2);

        when(customerRepo.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        assertThrows(BusinessRuleViolationException.class, () -> service.placeOrder(CUSTOMER_ID, deliveryDate, null));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    public void testCreateOrderWithEmptyCartThrows() {
        Date deliveryDate = Date.valueOf(LocalDate.now().plusDays(2));
        Product product = createProduct(15.0, 5);
        Customer customer = createCustomerWithCart(product, 0);

        when(customerRepo.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        assertThrows(BusinessRuleViolationException.class, () -> service.placeOrder(CUSTOMER_ID, deliveryDate, null));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    public void testCancelOrder() {
        int orderId = 42;
        Product product = createProduct(15.0, 5);
        Customer customer = new Customer("customer@mail.com", "password123", "Hamza");

        Order order = new Order(LocalDateTime.now(), Date.valueOf(LocalDate.now().plusDays(2)), Order.OrderStatus.Pending, customer);
        OrderItem oi = new OrderItem(2, 15.0, order, product);
        List<OrderItem> items = new ArrayList<>();
        items.add(oi);

        order.setOrderItems(items);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.cancelOrder(orderId);

        assertEquals(Order.OrderStatus.Cancelled, order.getStatus());
        assertEquals(7, product.getAvailableQuantity());
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    public void testCancelOrderNotFoundThrows() {
        int orderId = 99;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.cancelOrder(orderId));
        verify(orderRepository, times(1)).findById(orderId);
    }

    @Test
    public void testCancelOrderAfter24HoursThrows() {
        int orderId = 42;
        Product product = createProduct(15.0, 5);
        Customer customer = new Customer("customer@mail.com", "password123", "Hamza");
        Order order = new Order(LocalDateTime.now(), Date.valueOf(LocalDate.now()), Order.OrderStatus.Pending, customer);
        order.setOrderItems(List.of(new OrderItem(2, 15.0, order, product)));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
            service.cancelOrder(orderId)
        );
        assertEquals("Order cannot be cancelled within 24 hours of delivery.", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    public void testCancelOrderDeliveredThrows() {
        int orderId = 77;
        Product product = createProduct(15.0, 5);
        Customer customer = new Customer("customer@mail.com", "password123", "Hamza");
        Order order = new Order(LocalDateTime.now(), Date.valueOf(LocalDate.now().plusDays(2)), Order.OrderStatus.Delivered, customer);
        order.setOrderItems(List.of(new OrderItem(2, 15.0, order, product)));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
            service.cancelOrder(orderId)
        );
        assertEquals("Order cannot be cancelled once delivered or already cancelled.", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }
}
