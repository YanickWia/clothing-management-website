package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.LoginRequestDto;
import com.mcgill.ecse321.backend.dto.response.AuthResponseDto;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AuthServiceIntegrationTests {

  @Autowired
  private TestRestTemplate client;

  @Autowired
  private EmployeeRepository employeeRepository;

  @BeforeEach
  public void setup() {
    employeeRepository.deleteAll();
  }

  @Test
  public void testLoginValidEmployee() {
    employeeRepository.save(new Employee("employee@mail.com", "password123", "Hamza"));

    LoginRequestDto request = new LoginRequestDto();
    request.setEmail("employee@mail.com");
    request.setPassword("password123");

    ResponseEntity<AuthResponseDto> response =
        client.postForEntity("/api/auth/login", request, AuthResponseDto.class);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    AuthResponseDto body = response.getBody();
    assertNotNull(body);
    assertEquals("employee@mail.com", body.getEmail());
    assertEquals("Hamza", body.getName());
    assertEquals("EMPLOYEE", body.getRole());
  }

  @Test
  public void testLoginInvalidPassword() {
    employeeRepository.save(new Employee("employee@mail.com", "password123", "Hamza"));

    LoginRequestDto request = new LoginRequestDto();
    request.setEmail("employee@mail.com");
    request.setPassword("wrong");

    ResponseEntity<String> response =
      client.postForEntity("/api/auth/login", request, String.class);

    // Invalid password now results in 401 Unauthorized
    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
  }

  @Test
  public void testLoginNoAccount() {
    LoginRequestDto request = new LoginRequestDto();
    request.setEmail("none@mail.com");
    request.setPassword("test");

    ResponseEntity<String> response =
      client.postForEntity("/api/auth/login", request, String.class);

    // No account for given email also results in 401 Unauthorized
    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
  }
}
