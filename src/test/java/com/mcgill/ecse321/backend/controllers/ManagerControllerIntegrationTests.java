package com.mcgill.ecse321.backend.controllers;


import com.mcgill.ecse321.backend.dto.requests.AccountRequestDto;
import com.mcgill.ecse321.backend.dto.response.ManagerDto;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ManagerControllerIntegrationTests {

  @Autowired
  private TestRestTemplate client;

  @Autowired
  private ManagerRepository managerRepository;

  private final String VALID_EMAIL = "manager@mail.com";
  private final String VALID_PASSWORD = "password123";
  private final String VALID_NAME = "Hamza";

  private int validId;

  @Test
  @Order(1)
  public void testCreateValidManager() {
    managerRepository.deleteAll();
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail(VALID_EMAIL);
    request.setPassword(VALID_PASSWORD);
    request.setName(VALID_NAME);

    ResponseEntity<ManagerDto> response = client.postForEntity("/api/managers", request, ManagerDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());

    ManagerDto createdManager = response.getBody();
    assertNotNull(createdManager);
    assertTrue(createdManager.getId() > 0);
    assertEquals("manager@mail.com", createdManager.getEmail());
    assertEquals("Hamza", createdManager.getName());

    validId = createdManager.getId();
  }

  @Test
  @Order(2)
  public void testManagerExistsEndpointTrue() {
    ResponseEntity<Boolean> response = client.getForEntity("/api/managers/exists", Boolean.class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(Boolean.TRUE, response.getBody());
  }

  @Test
  @Order(3)
  public void testCreateManagerMissingRequesterIdWhenManagerExists() {
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail("another-manager@mail.com");
    request.setPassword("password123");
    request.setName("Another Manager");

    ResponseEntity<String> response =
      client.postForEntity("/api/managers", request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
  }

  @Test
  @Order(4)
  public void testGetManagerByValidId() {
    String url = "/api/managers/" + validId + "?requesterId=" + validId;

    ResponseEntity<ManagerDto> response = client.getForEntity(url, ManagerDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    ManagerDto manager = response.getBody();
    assertNotNull(manager);
    assertEquals(validId, manager.getId());
    assertEquals(VALID_EMAIL, manager.getEmail());
    assertEquals(VALID_NAME, manager.getName());
  }

  @Test
  @Order(5)
  public void testGetAllManagers() {
    String url = "/api/managers?requesterId=" + validId;

    ResponseEntity<ManagerDto[]> response = client.getForEntity(url, ManagerDto[].class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    ManagerDto[] managers = response.getBody();
    assertNotNull(managers);
    assertTrue(managers.length > 0);
    for (ManagerDto manager : managers) {
      assertNotNull(manager);
      assertTrue(manager.getId() > 0);
    }
    assertEquals(1, managers.length);
    assertEquals(validId, managers[0].getId());
    assertEquals(VALID_EMAIL, managers[0].getEmail());
    assertEquals(VALID_NAME, managers[0].getName());
  }

  @Test
  @Order(6)
  public void testCreateManagerWithDuplicateEmail() {
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail(VALID_EMAIL); // same email as the already-created employee
    request.setPassword("anotherPassword123");
    request.setName("Another Employee");

    ResponseEntity<String> response =
      client.postForEntity("/api/managers?requesterId=" + validId, request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  @Order(7)
  public void testUpdateManagerValid() {
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail("updated@mail.com");
    request.setPassword("newpassword123");
    request.setName("Updated Hamza");

    org.springframework.http.HttpEntity<AccountRequestDto> entity =
        new org.springframework.http.HttpEntity<>(request);

    ResponseEntity<ManagerDto> response = client.exchange(
      "/api/managers/" + validId + "?requesterId=" + validId,
        org.springframework.http.HttpMethod.PUT,
        entity,
        ManagerDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    ManagerDto updatedManager = response.getBody();
    assertNotNull(updatedManager);
    assertEquals(validId, updatedManager.getId());
    assertEquals("updated@mail.com", updatedManager.getEmail());
    assertEquals("Updated Hamza", updatedManager.getName());
  }

  @Test
  @Order(8)
  public void testDeleteManagerValid() {
    ResponseEntity<Void> response = client.exchange(
        "/api/managers/" + validId + "?requesterId=" + validId,
        org.springframework.http.HttpMethod.DELETE,
        null,
        Void.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
  }

  @Test
  @Order(9)
  public void testGetManagerByInvalidId() {
    Manager authManager = new Manager("auth_" + System.nanoTime() + "@mail.com", VALID_PASSWORD, "Manager");
    int requesterId = managerRepository.save(authManager).getId();

    ResponseEntity<String> response =
      client.getForEntity("/api/managers/999999?requesterId=" + requesterId, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  @Order(10)
  public void testCreateManagerWithEmptyEmail() {
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail("   ");
    request.setPassword("password123");
    request.setName("Hamza");

    ResponseEntity<String> response =
      client.postForEntity("/api/managers?requesterId=" + validId, request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }


}
