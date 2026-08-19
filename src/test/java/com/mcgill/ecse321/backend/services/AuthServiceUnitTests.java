package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.UnauthorizedException;
import com.mcgill.ecse321.backend.model.Account;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceUnitTests {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private EmployeeRepository employeeRepository;

  @Mock
  private ManagerRepository managerRepository;

  @InjectMocks
  private AuthService authService;

  @Test
  public void testLoginValidManager() {
    Manager manager = new Manager("manager@mail.com", "password123", "BigBoss");

    when(managerRepository.findByEmail("manager@mail.com")).thenReturn(Optional.of(manager));

    Account result = authService.login("manager@mail.com", "password123");

    assertNotNull(result);
    assertEquals("manager@mail.com", result.getEmail());
    assertTrue(result instanceof Manager);

    verify(managerRepository).findByEmail("manager@mail.com");
    verify(employeeRepository, never()).findByEmail(anyString());
    verify(customerRepository, never()).findByEmail(anyString());
  }

  @Test
  public void testLoginValidEmployee() {
    Employee employee = new Employee("employee@mail.com", "password123", "Hamza");

    when(managerRepository.findByEmail("employee@mail.com")).thenReturn(Optional.empty());
    when(employeeRepository.findByEmail("employee@mail.com")).thenReturn(Optional.of(employee));

    Account result = authService.login("employee@mail.com", "password123");

    assertNotNull(result);
    assertEquals("employee@mail.com", result.getEmail());
    assertTrue(result instanceof Employee);
  }

  @Test
  public void testLoginWrongPassword() {
    Employee employee = new Employee("employee@mail.com", "apassword", "Hamza");

    when(managerRepository.findByEmail("employee@mail.com")).thenReturn(Optional.empty());
    when(employeeRepository.findByEmail("employee@mail.com")).thenReturn(Optional.of(employee));

    UnauthorizedException e = assertThrows(UnauthorizedException.class, () ->
      authService.login("employee@mail.com", "wrongpassword"));

    assertEquals("Invalid email or password.", e.getMessage());
  }

  @Test
  public void testLoginNoAccountFound() {
    when(managerRepository.findByEmail("fake@mail.com")).thenReturn(Optional.empty());
    when(employeeRepository.findByEmail("fake@mail.com")).thenReturn(Optional.empty());
    when(customerRepository.findByEmail("fake@mail.com")).thenReturn(Optional.empty());

    UnauthorizedException e = assertThrows(UnauthorizedException.class, () ->
      authService.login("fake@mail.com", "password123"));

    assertEquals("Invalid email or password.", e.getMessage());
  }

  @Test
  public void testLoginTrimsFields() {
    Employee employee = new Employee("employee@mail.com", "password123", "Hamza");

    when(managerRepository.findByEmail("employee@mail.com")).thenReturn(Optional.empty());
    when(employeeRepository.findByEmail("employee@mail.com")).thenReturn(Optional.of(employee));

    Account result = authService.login("  employee@mail.com  ", "  password123  ");

    assertNotNull(result);
    assertEquals("employee@mail.com", result.getEmail());
  }

  @Test
  public void testGetRoleManager() {
    Manager manager = new Manager("manager@mail.com", "password123", "Boss");
    assertEquals("MANAGER", authService.getRole(manager));
  }

  @Test
  public void testGetRoleEmployee() {
    Employee employee = new Employee("employee@mail.com", "password123", "Hamza");
    assertEquals("EMPLOYEE", authService.getRole(employee));
  }
}
