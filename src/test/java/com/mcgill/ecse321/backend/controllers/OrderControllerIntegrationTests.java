package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.OrderRequestDto;
import com.mcgill.ecse321.backend.dto.requests.OrderStatusUpdateRequestDto;
import com.mcgill.ecse321.backend.dto.response.OrderResponseDto;
import com.mcgill.ecse321.backend.model.*;
import com.mcgill.ecse321.backend.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OrderControllerIntegrationTests {

  @Autowired
  private TestRestTemplate client;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private ProductRepository productRepository;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private CartItemRepository cartItemRepository;

  @Autowired
  private ShoppingCartRepository shoppingCartRepository;

  @Autowired
  private OrderItemRepository orderItemRepository;

  @Autowired
  private ManagerRepository managerRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  private int validCustomerId;
  private int validProductId;

  private int createManagerAndGetId() {
    Manager manager = new Manager("manager" + System.nanoTime() + "@mail.com", "password123", "Manager");
    return managerRepository.save(manager).getId();
  }

  private int createEmployeeAndGetId() {
    Employee employee = new Employee("employee" + System.nanoTime() + "@mail.com", "password123", "Employee");
    return employeeRepository.save(employee).getId();
  }

  @BeforeEach
  public void setup() {

    orderItemRepository.deleteAll();
    orderRepository.deleteAll();
    cartItemRepository.deleteAll();
    customerRepository.deleteAll();
    shoppingCartRepository.deleteAll();
    productRepository.deleteAll();

    Product product = new Product(
        "Test Product",
        "desc",
        10.0,
        100,
        "M",
        "Red",
        "Test"
    );

    product = productRepository.save(product);

    Customer customer = new Customer("customer@mail.com", "password123", "Hamza");

    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);

    CartItem item = new CartItem(2, cart, product);
    cart.getCartItems().add(item);

    customer = customerRepository.save(customer);

    validCustomerId = customer.getId();
    validProductId = product.getId();
  }

  private OrderRequestDto buildOrderRequest(int customerId, Date deliveryDate) {
    return new OrderRequestDto(customerId, deliveryDate, false, null);
  }

  private OrderResponseDto createValidOrder() {
    OrderRequestDto request = buildOrderRequest(
        validCustomerId,
        Date.valueOf(LocalDate.now().plusDays(1))
    );

    ResponseEntity<OrderResponseDto> response =
      client.postForEntity("/api/orders?requesterId=" + validCustomerId, request, OrderResponseDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());

    return response.getBody();
  }

  @Test
  public void testCreateValidOrder() {
    OrderResponseDto order = createValidOrder();

    assertTrue(order.getId() > 0);
    assertEquals(validCustomerId, order.getCustomerID());
    assertEquals(Order.OrderStatus.Pending, order.getStatus());
  }

  @Test
  public void testGetOrderById() {
    OrderResponseDto createdOrder = createValidOrder();

    String url = "/api/orders/" + createdOrder.getId() + "?requesterId=" + validCustomerId;

    ResponseEntity<OrderResponseDto> response =
        client.getForEntity(url, OrderResponseDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    OrderResponseDto order = response.getBody();
    assertNotNull(order);

    assertEquals(createdOrder.getId(), order.getId());
    assertEquals(validCustomerId, order.getCustomerID());
    assertEquals(Order.OrderStatus.Pending, order.getStatus());
  }

  @Test
  public void testGetOrdersByCustomer() {
    OrderResponseDto createdOrder = createValidOrder();

    String url = "/api/orders/customer/" + validCustomerId + "?requesterId=" + validCustomerId;

    ResponseEntity<OrderResponseDto[]> response =
        client.getForEntity(url, OrderResponseDto[].class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    OrderResponseDto[] orders = response.getBody();
    assertNotNull(orders);

    assertTrue(orders.length > 0);
    assertEquals(createdOrder.getId(), orders[0].getId());
  }

  @Test
  public void testCancelOrderValid() {
    OrderResponseDto createdOrder = createValidOrder();

    int employeeId = createEmployeeAndGetId();

    ResponseEntity<Void> response = client.exchange(
      "/api/orders/" + createdOrder.getId() + "/cancel?requesterId=" + employeeId,
        HttpMethod.PUT,
        null,
        Void.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    Order cancelledOrder = orderRepository.findById(createdOrder.getId()).orElseThrow();
    Product product = productRepository.findById(validProductId).orElseThrow();

    assertEquals(Order.OrderStatus.Cancelled, cancelledOrder.getStatus());
    assertEquals(100, product.getAvailableQuantity());
  }

  @Test
  public void testGetOrderInvalidId() {

    ResponseEntity<String> response =
        client.getForEntity("/api/orders/999999?requesterId=" + validCustomerId, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  public void testCreateOrderWithInvalidCustomerId() {
    OrderRequestDto request = buildOrderRequest(
        999999,
        Date.valueOf(LocalDate.now().plusDays(1))
    );

    int managerId = createManagerAndGetId();

    ResponseEntity<String> response =
      client.postForEntity("/api/orders?requesterId=" + managerId, request, String.class);

    assertNotNull(response);
    // Only customers can place orders; manager requester should be unauthorized
    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
  }

  @Test
  public void testCreateOrderWithPastDeliveryDate() {
    OrderRequestDto request = buildOrderRequest(
        validCustomerId,
        Date.valueOf(LocalDate.now().minusDays(1))
    );

    ResponseEntity<String> response =
      client.postForEntity("/api/orders?requesterId=" + validCustomerId, request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  public void testGetOrdersByInvalidCustomerId() {
    int managerId = createManagerAndGetId();

    ResponseEntity<String> response =
      client.getForEntity("/api/orders/customer/999999?requesterId=" + managerId, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  public void testCancelOrderInvalidId() {
    int employeeId = createEmployeeAndGetId();

    ResponseEntity<String> response = client.exchange(
      "/api/orders/999999/cancel?requesterId=" + employeeId,
        HttpMethod.PUT,
        null,
        String.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }


  @Test
  public void testCancelOrderAfter24Hours() {
    OrderResponseDto createdOrder = createValidOrder();
    Order persistedOrder = orderRepository.findById(createdOrder.getId()).orElseThrow();
    persistedOrder.setDeliveryDate(Date.valueOf(LocalDate.now()));
    orderRepository.save(persistedOrder);

    int employeeId = createEmployeeAndGetId();

    ResponseEntity<String> response = client.exchange(
      "/api/orders/" + createdOrder.getId() + "/cancel?requesterId=" + employeeId,
        HttpMethod.PUT,
        null,
        String.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  public void testEmployeeCanViewAllOrders() {
    OrderResponseDto createdOrder = createValidOrder();

    int employeeId = createEmployeeAndGetId();

    ResponseEntity<OrderResponseDto[]> response =
        client.getForEntity("/api/orders/all?requesterId=" + employeeId, OrderResponseDto[].class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    OrderResponseDto[] orders = response.getBody();
    assertNotNull(orders);
    assertTrue(orders.length >= 1);
    boolean found = false;
    for (OrderResponseDto o : orders) {
      if (o.getId() == createdOrder.getId()) {
        found = true;
        assertEquals(Order.OrderStatus.Pending, o.getStatus());
      }
    }
    assertTrue(found);
  }

  @Test
  public void testEmployeeCanUpdateOrderStatus() {
    OrderResponseDto createdOrder = createValidOrder();
    int employeeId = createEmployeeAndGetId();

    String json = "{\"status\":\"PREPARED\"}";
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<String> entity = new HttpEntity<>(json, headers);

    ResponseEntity<OrderResponseDto> response = client.exchange(
      "/api/orders/" + createdOrder.getId() + "/status?requesterId=" + employeeId,
        HttpMethod.PUT,
        entity,
        OrderResponseDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    OrderResponseDto updated = response.getBody();
    assertNotNull(updated);
    assertEquals(Order.OrderStatus.Prepared, updated.getStatus());
  }

  @Test
  public void testUpdateOrderStatusInvalidStatusRejected() {
    OrderResponseDto createdOrder = createValidOrder();
    int employeeId = createEmployeeAndGetId();

    String invalidJson = "{\"status\":\"INVALID\"}";
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<String> entity = new HttpEntity<>(invalidJson, headers);

    ResponseEntity<String> response = client.exchange(
      "/api/orders/" + createdOrder.getId() + "/status?requesterId=" + employeeId,
        HttpMethod.PUT,
        entity,
        String.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  public void testInvalidOrderStateTransition(){
      // OrderStatus Pending -> Delivered is not a valid transition.
      // An Employee shouldn't be able to update.

      OrderResponseDto createdOrder = createValidOrder();
      int employeeId = createEmployeeAndGetId();

      String invalidJson = "{\"status\":\"DELIVERED\"}";
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      HttpEntity<String> entity = new HttpEntity<>(invalidJson, headers);

      ResponseEntity<String> response = client.exchange(
              "/api/orders/" + createdOrder.getId() + "/status?requesterId=" + employeeId,
              HttpMethod.PUT,
              entity,
              String.class
      );

      assertNotNull(response);
      assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

}