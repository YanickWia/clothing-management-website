package com.mcgill.ecse321.backend.services;


import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceUnitTests {

  @Mock
  private EmployeeRepository employeeRepository;

  @Mock
  private AccountValidationService accountValidationService;

  @InjectMocks
  private EmployeeService employeeService;



  @Test
  public void testCreateValidEmployee() {
    String email = "employee@mail.com";
    String password = "password123";
    String name = "Hamza";

    when(accountValidationService.checkEmailUniqueness(email)).thenReturn(true);
    when(employeeRepository.save(any(Employee.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Employee created = employeeService.createEmployee(email, password, name);

    assertNotNull(created);
    assertEquals(email, created.getEmail());
    assertEquals(password, created.getPassword());
    assertEquals(name, created.getName());

    verify(employeeRepository, times(1)).save(any(Employee.class));
  }

  @Test
  public void testCreateEmployeeTrimsFields() {

    when(employeeRepository.save(any(Employee.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(accountValidationService.checkEmailUniqueness("employee@mail.com")).thenReturn(true);

    Employee created = employeeService.createEmployee(
        "  employee@mail.com  ",
        "  password123  ",
        "  hamza  "
    );

    assertNotNull(created);
    assertEquals("employee@mail.com", created.getEmail());
    assertEquals("password123", created.getPassword());
    assertEquals("hamza", created.getName());

    verify(employeeRepository, times(1)).save(any(Employee.class));
  }


  @Test
  public void testUpdateEmployeeWithDuplicateEmail() {
    Employee employee = new Employee("old@mail.com", "oldpass", "Old Name");

    when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
    when(accountValidationService.checkEmailUniqueness("taken@mail.com")).thenReturn(false);

    BusinessRuleViolationException e = assertThrows(BusinessRuleViolationException.class, () ->
        employeeService.updateEmployee(1, "taken@mail.com", "New Name", "newpass"));

    assertEquals("Email already in use", e.getMessage());
    verify(employeeRepository).findById(1);
    verify(employeeRepository, never()).save(any(Employee.class));
  }

  @Test
  public void testDeleteEmployeeValid() {
    when(employeeRepository.existsById(1)).thenReturn(true);

    employeeService.deleteEmployee(1);

    verify(employeeRepository).existsById(1);
    verify(employeeRepository).deleteById(1);
  }

  @Test
  public void testCreateEmployeeWithEmptyEmail() {
    BusinessRuleViolationException e = assertThrows(BusinessRuleViolationException.class, () ->
        employeeService.createEmployee("   ", "password123", "Hamza"));

    assertEquals("Email cannot be empty", e.getMessage());
    verify(employeeRepository, never()).save(any(Employee.class));
  }

  @Test
  public void testCreateEmployeeWithDuplicateEmail() {
    when(accountValidationService.checkEmailUniqueness("employee@mail.com")).thenReturn(false);

    BusinessRuleViolationException e = assertThrows(BusinessRuleViolationException.class, () ->
        employeeService.createEmployee("employee@mail.com", "password123", "Hamza"));

    assertEquals("Email already in use", e.getMessage());
    verify(employeeRepository, never()).save(any(Employee.class));
  }

}
