package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.AddressRequestDto;
import com.mcgill.ecse321.backend.dto.requests.CustomerRequestDto;
import com.mcgill.ecse321.backend.dto.requests.CustomerUpdateDto;
import com.mcgill.ecse321.backend.dto.response.CustomerDto;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CustomerControllerIntegrationTests {

  @Autowired
  private TestRestTemplate client;

  @Autowired
  private ManagerRepository managerRepository;

  private final String VALID_PASSWORD = "password123";
  private final String VALID_NAME = "Hamza";
  private final String VALID_STREET = "123 Main St";
  private final String VALID_CITY = "Montreal";
  private final String VALID_POSTAL_CODE = "H3A 1A1";
  private final String VALID_COUNTRY = "Canada";

  private String uniqueEmail(String prefix) {
    return prefix + System.nanoTime() + "@mail.com";
  }

  private int createManagerAndGetId() {
    Manager manager = new Manager(uniqueEmail("manager"), "password123", "Manager");
    return managerRepository.save(manager).getId();
  }

  private CustomerDto createValidCustomer(String email, String name) {
    CustomerRequestDto request = new CustomerRequestDto();
    request.setEmail(email);
    request.setPassword(VALID_PASSWORD);
    request.setName(name);
    request.setStreet(VALID_STREET);
    request.setCity(VALID_CITY);
    request.setPostalCode(VALID_POSTAL_CODE);
    request.setCountry(VALID_COUNTRY);

    ResponseEntity<CustomerDto> response =
        client.postForEntity("/api/customers", request, CustomerDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());

    return response.getBody();
  }

  @Test
  public void testCreateValidCustomer(){
    String email = uniqueEmail("create");
    CustomerDto createdCustomer = createValidCustomer(email, VALID_NAME);
    assertTrue(createdCustomer.getId() > 0);
    assertEquals(email, createdCustomer.getEmail());
    assertEquals(VALID_NAME, createdCustomer.getName());

    assertNotNull(createdCustomer.getAddress());
    assertEquals(VALID_STREET, createdCustomer.getAddress().getStreet());
    assertEquals(VALID_CITY, createdCustomer.getAddress().getCity());
    assertEquals(VALID_POSTAL_CODE, createdCustomer.getAddress().getPostalCode());
    assertEquals(VALID_COUNTRY, createdCustomer.getAddress().getCountry());
  }

  @Test
  public void testGetCustomerByValidId() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("getbyid"), VALID_NAME);

    ResponseEntity<CustomerDto> response =
        client.getForEntity("/api/customers/" + createdCustomer.getId() + "?requesterId=" + createdCustomer.getId(), CustomerDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    CustomerDto customer = response.getBody();
    assertNotNull(customer);
    assertEquals(createdCustomer.getId(), customer.getId());
    assertEquals(createdCustomer.getEmail(), customer.getEmail());
    assertEquals(VALID_NAME, customer.getName());
    assertNotNull(customer.getAddress());
    assertEquals(VALID_CITY, customer.getAddress().getCity());
  }

  @Test
  public void testGetAllCustomers() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("getall"), VALID_NAME);

    int managerId = createManagerAndGetId();

    ResponseEntity<CustomerDto[]> response = client.getForEntity("/api/customers?requesterId=" + managerId, CustomerDto[].class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    CustomerDto[] customers = response.getBody();
    assertNotNull(customers);

    boolean foundCreated = false;
    for (CustomerDto customer : customers) {
      if (customer.getId() == createdCustomer.getId()) {
        foundCreated = true;
        assertEquals(createdCustomer.getEmail(), customer.getEmail());
        assertEquals(VALID_NAME, customer.getName());
      }
    }
    assertTrue(foundCreated);
  }

  @Test
  public void testCreateCustomerWithDuplicateEmail() {
    String duplicateEmail = uniqueEmail("dup");
    createValidCustomer(duplicateEmail, VALID_NAME);

    CustomerRequestDto request = new CustomerRequestDto();
    request.setEmail(duplicateEmail);
    request.setPassword("double_password");
    request.setName("double_name");
    request.setStreet("street name");
    request.setCity("invalid city");
    request.setPostalCode("12345");
    request.setCountry("canada");

    ResponseEntity<String> response =
        client.postForEntity("/api/customers", request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  public void testUpdateCustomerValid() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("update"), VALID_NAME);

    CustomerUpdateDto request = new CustomerUpdateDto();
    request.setEmail("updatedcustomer@mail.com");
    request.setPassword("newpassword123");
    request.setName("Updated Hamza");

    HttpEntity<CustomerUpdateDto> entity = new HttpEntity<>(request);

    ResponseEntity<CustomerDto> response = client.exchange(
  	"/api/customers/" + createdCustomer.getId() + "?requesterId=" + createdCustomer.getId(),
        HttpMethod.PUT,
        entity,
        CustomerDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    CustomerDto updatedCustomer = response.getBody();
    assertNotNull(updatedCustomer);
    assertEquals(createdCustomer.getId(), updatedCustomer.getId());
    assertEquals("updatedcustomer@mail.com", updatedCustomer.getEmail());
    assertEquals("Updated Hamza", updatedCustomer.getName());
  }

  @Test
  public void testUpdateCustomerAddressValid() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("address"), VALID_NAME);

    AddressRequestDto request = new AddressRequestDto();
    request.setStreet("456 Updated St");
    request.setCity("Laval");
    request.setPostalCode("H7A 2B2");
    request.setCountry("Canada");

    HttpEntity<AddressRequestDto> entity = new HttpEntity<>(request);

    ResponseEntity<CustomerDto> response = client.exchange(
  	"/api/customers/" + createdCustomer.getId() + "/address?requesterId=" + createdCustomer.getId(),
        HttpMethod.PUT,
        entity,
        CustomerDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    CustomerDto updatedCustomer = response.getBody();
    assertNotNull(updatedCustomer);
  assertEquals(createdCustomer.getId(), updatedCustomer.getId());
    assertNotNull(updatedCustomer.getAddress());
    assertEquals("456 Updated St", updatedCustomer.getAddress().getStreet());
    assertEquals("Laval", updatedCustomer.getAddress().getCity());
    assertEquals("H7A 2B2", updatedCustomer.getAddress().getPostalCode());
    assertEquals("Canada", updatedCustomer.getAddress().getCountry());
  }

  @Test
  public void testCreateLoyaltyAccountForCustomer() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("loyalty-create"), VALID_NAME);

    ResponseEntity<CustomerDto> response = client.postForEntity(
        "/api/customers/" + createdCustomer.getId() + "/loyaltyAccount?requesterId=" + createdCustomer.getId(),
        null,
        CustomerDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    CustomerDto updated = response.getBody();
    assertNotNull(updated);
    assertEquals(createdCustomer.getId(), updated.getId());
    assertEquals(0, updated.getLoyaltyPoints());
  }

  @Test
  public void testDeleteLoyaltyAccountForCustomer() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("loyalty-delete"), VALID_NAME);

    ResponseEntity<CustomerDto> createResponse = client.postForEntity(
        "/api/customers/" + createdCustomer.getId() + "/loyaltyAccount?requesterId=" + createdCustomer.getId(),
        null,
        CustomerDto.class
    );
    assertEquals(HttpStatus.OK, createResponse.getStatusCode());

    ResponseEntity<CustomerDto> deleteResponse = client.exchange(
        "/api/customers/" + createdCustomer.getId() + "/loyaltyAccount?requesterId=" + createdCustomer.getId(),
        HttpMethod.DELETE,
        null,
        CustomerDto.class
    );

    assertNotNull(deleteResponse);
    assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());

    CustomerDto updated = deleteResponse.getBody();
    assertNotNull(updated);
    assertNull(updated.getLoyaltyPoints());
  }

  @Test
  public void testDeleteCustomerValid() {
    CustomerDto createdCustomer = createValidCustomer(uniqueEmail("delete"), VALID_NAME);

    ResponseEntity<Void> response = client.exchange(
      "/api/customers/" + createdCustomer.getId() + "?requesterId=" + createdCustomer.getId(),
        HttpMethod.DELETE,
        null,
        Void.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

    ResponseEntity<String> getAfterDelete =
    client.getForEntity("/api/customers/" + createdCustomer.getId() + "?requesterId=" + createdCustomer.getId(), String.class);
  // After deletion, the requester no longer exists as a customer, so this is treated as unauthorized.
  assertEquals(HttpStatus.UNAUTHORIZED, getAfterDelete.getStatusCode());
  }

  @Test
  public void testGetCustomerByInvalidId() {
  CustomerDto createdCustomer = createValidCustomer(uniqueEmail("invalid"), VALID_NAME);
  ResponseEntity<String> response = client.getForEntity(
    "/api/customers/999999?requesterId=" + createdCustomer.getId(), String.class);

  assertNotNull(response);
  // Customer is not allowed to access another customer's (or non-existent) resources
  assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
  }

  @Test
  public void testCreateCustomerWithEmptyEmail() {
    CustomerRequestDto request = new CustomerRequestDto();
    request.setEmail("   ");
    request.setPassword("password123");
    request.setName("Hamza");
    request.setStreet("123 Main St");
    request.setCity("Montreal");
    request.setPostalCode("H3A 1A1");
    request.setCountry("Canada");

    ResponseEntity<String> response = client.postForEntity("/api/customers", request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }
}
