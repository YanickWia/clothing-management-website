package com.mcgill.ecse321.backend.controllers;


import com.mcgill.ecse321.backend.dto.requests.AccountRequestDto;
import com.mcgill.ecse321.backend.dto.response.EmployeeDto;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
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
public class EmployeeControllerIntegrationTests {

  @Autowired
  private TestRestTemplate client;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private ManagerRepository managerRepository;

  private final String VALID_EMAIL = "employee@mail.com";
  private final String VALID_PASSWORD = "password123";
  private final String VALID_NAME = "Hamza";

  @BeforeEach
  public void setup() {
    employeeRepository.deleteAll();
    managerRepository.deleteAll();
  }

  private int createManagerAndGetId() {
    Manager manager = new Manager("manager" + System.nanoTime() + "@mail.com", VALID_PASSWORD, "Manager");
    return managerRepository.save(manager).getId();
  }

  private EmployeeDto createValidEmployee(String email, String name) {
    int managerId = createManagerAndGetId();
    AccountRequestDto request = new AccountRequestDto();
    request.setEmail(email);
    request.setPassword(VALID_PASSWORD);
    request.setName(name);

    ResponseEntity<EmployeeDto> response =
      client.postForEntity("/api/employees?requesterId=" + managerId, request, EmployeeDto.class);

    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());

    return response.getBody();
  }

  @Test
  public void testCreateValidEmployee() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);
    assertTrue(createdEmployee.getId() > 0);
    assertEquals(VALID_EMAIL, createdEmployee.getEmail());
    assertEquals(VALID_NAME, createdEmployee.getName());
  }

  @Test
  public void testGetEmployeeByValidId() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);

    int managerId = createManagerAndGetId();

    ResponseEntity<EmployeeDto> response = client.getForEntity(
      "/api/employees/" + createdEmployee.getId() + "?requesterId=" + managerId,
        EmployeeDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    EmployeeDto employee = response.getBody();
    assertNotNull(employee);
    assertEquals(createdEmployee.getId(), employee.getId());
    assertEquals(VALID_EMAIL, employee.getEmail());
    assertEquals(VALID_NAME, employee.getName());
  }

  @Test
  public void testGetEmployeeBySelfRequesterId() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);

    ResponseEntity<EmployeeDto> response = client.getForEntity(
      "/api/employees/" + createdEmployee.getId() + "?requesterId=" + createdEmployee.getId(),
        EmployeeDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    EmployeeDto employee = response.getBody();
    assertNotNull(employee);
    assertEquals(createdEmployee.getId(), employee.getId());
    assertEquals(VALID_EMAIL, employee.getEmail());
    assertEquals(VALID_NAME, employee.getName());
  }

  @Test
  public void testGetAllEmployees() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);

    int managerId = createManagerAndGetId();

    String url = "/api/employees?requesterId=" + managerId;
    ResponseEntity<EmployeeDto[]> response = client.getForEntity(url, EmployeeDto[].class);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    EmployeeDto[] employees = response.getBody();
    assertNotNull(employees);
    assertTrue(employees.length > 0);
    for (EmployeeDto employee : employees) {
      assertNotNull(employee);
      assertTrue(employee.getId() > 0);
    }

    boolean foundCreated = false;
    for (EmployeeDto employee : employees) {
      if (employee.getId() == createdEmployee.getId()) {
        foundCreated = true;
        assertEquals(VALID_EMAIL, employee.getEmail());
        assertEquals(VALID_NAME, employee.getName());
      }
    }
    assertTrue(foundCreated);
  }

  @Test
  public void testCreateEmployeeWithDuplicateEmail() {
    createValidEmployee(VALID_EMAIL, VALID_NAME);

    int managerId = createManagerAndGetId();

    AccountRequestDto request = new AccountRequestDto();
    request.setEmail(VALID_EMAIL);
    request.setPassword("anotherPassword123");
    request.setName("Another Employee");

    ResponseEntity<String> response =
      client.postForEntity("/api/employees?requesterId=" + managerId, request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }


  @Test
  public void testUpdateEmployeeValid() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);

    int managerId = createManagerAndGetId();

    AccountRequestDto request = new AccountRequestDto();
    request.setEmail("updateemployee@email.com");
    request.setPassword("newpassword123");
    request.setName("Updated Hamza");

    HttpEntity<AccountRequestDto> entity = new HttpEntity<>(request);
    ResponseEntity<EmployeeDto> response = client.exchange(
      "/api/employees/" + createdEmployee.getId() + "?requesterId=" + managerId,
        HttpMethod.PUT,
        entity,
        EmployeeDto.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    EmployeeDto updatedEmployee = response.getBody();
    assertNotNull(updatedEmployee);
    assertEquals(createdEmployee.getId(), updatedEmployee.getId());
    assertEquals("updateemployee@email.com", updatedEmployee.getEmail());
    assertEquals("Updated Hamza", updatedEmployee.getName());
  }

  @Test
  public void testDeleteEmployeeValid() {
    EmployeeDto createdEmployee = createValidEmployee(VALID_EMAIL, VALID_NAME);

    int managerId = createManagerAndGetId();

    ResponseEntity<Void> response = client.exchange(
      "/api/employees/" + createdEmployee.getId() + "?requesterId=" + managerId,
        HttpMethod.DELETE,
        null,
        Void.class
    );

    assertNotNull(response);
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
  }

  @Test
  public void testGetEmployeeByInvalidId() {
    int managerId = createManagerAndGetId();

    ResponseEntity<String> response =
      client.getForEntity("/api/employees/999999?requesterId=" + managerId, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  public void testCreateEmployeeWithEmptyEmail() {
    int managerId = createManagerAndGetId();

    AccountRequestDto request = new AccountRequestDto();
    request.setEmail("   ");
    request.setPassword("password123");
    request.setName("Hamza");

    ResponseEntity<String> response =
      client.postForEntity("/api/employees?requesterId=" + managerId, request, String.class);

    assertNotNull(response);
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

}