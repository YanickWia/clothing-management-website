package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.ForbiddenException;
import com.mcgill.ecse321.backend.exception.UnauthorizedException;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthorizationServiceUnitTests {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private EmployeeRepository employeeRepository;

  @Mock
  private ManagerRepository managerRepository;

  @InjectMocks
  private AuthorizationService authorizationService;

  @Test
  public void testRequireManagerFound() {
    Manager manager = new Manager("manager@mail.com", "password", "Boss");
    when(managerRepository.findById(1)).thenReturn(Optional.of(manager));

    Manager result = authorizationService.requireManager(1);

    assertNotNull(result);
    assertEquals("manager@mail.com", result.getEmail());
    verify(managerRepository).findById(1);
  }

  @Test
  public void testRequireManagerNotFoundThrowsUnauthorized() {
    when(managerRepository.findById(99)).thenReturn(Optional.empty());
    when(employeeRepository.existsById(99)).thenReturn(false);
    when(customerRepository.existsById(99)).thenReturn(false);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireManager(99));

    assertTrue(ex.getMessage().contains("Manager with id 99"));
  }

  @Test
  public void testRequireManagerWrongRoleThrowsForbidden() {
    when(managerRepository.findById(5)).thenReturn(Optional.empty());
    when(employeeRepository.existsById(5)).thenReturn(true);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireManager(5));

    assertTrue(ex.getMessage().contains("not a manager"));
  }

  @Test
  public void testRequireEmployeeFound() {
    Employee employee = new Employee("employee@mail.com", "password", "Emp");
    when(employeeRepository.findById(2)).thenReturn(Optional.of(employee));

    Employee result = authorizationService.requireEmployee(2);

    assertNotNull(result);
    assertEquals("employee@mail.com", result.getEmail());
    verify(employeeRepository).findById(2);
  }

  @Test
  public void testRequireEmployeeNotFoundThrowsUnauthorized() {
    when(employeeRepository.findById(77)).thenReturn(Optional.empty());
    when(managerRepository.existsById(77)).thenReturn(false);
    when(customerRepository.existsById(77)).thenReturn(false);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireEmployee(77));

    assertTrue(ex.getMessage().contains("Employee with id 77"));
  }

  @Test
  public void testRequireEmployeeWrongRoleThrowsForbidden() {
    when(employeeRepository.findById(6)).thenReturn(Optional.empty());
    when(managerRepository.existsById(6)).thenReturn(true);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireEmployee(6));

    assertTrue(ex.getMessage().contains("not an employee"));
  }

  @Test
  public void testRequireCustomerFound() {
    Customer customer = new Customer("customer@mail.com", "password", "Cust");
    when(customerRepository.findById(3)).thenReturn(Optional.of(customer));

    Customer result = authorizationService.requireCustomer(3);

    assertNotNull(result);
    assertEquals("customer@mail.com", result.getEmail());
    verify(customerRepository).findById(3);
  }

  @Test
  public void testRequireCustomerNotFoundThrowsUnauthorized() {
    when(customerRepository.findById(88)).thenReturn(Optional.empty());
    when(managerRepository.existsById(88)).thenReturn(false);
    when(employeeRepository.existsById(88)).thenReturn(false);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireCustomer(88));

    assertTrue(ex.getMessage().contains("Customer with id 88"));
  }

  @Test
  public void testRequireCustomerWrongRoleThrowsForbidden() {
    when(customerRepository.findById(7)).thenReturn(Optional.empty());
    when(employeeRepository.existsById(7)).thenReturn(true);

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireCustomer(7));

    assertTrue(ex.getMessage().contains("not a customer"));
  }

  @Test
  public void testRequireCustomerForIdSameCustomer() {
    Customer customer = new Customer("customer@mail.com", "password", "Cust");
    // simulate persisted id
    customer.setId(5);
    when(customerRepository.findById(5)).thenReturn(Optional.of(customer));

    Customer result = authorizationService.requireCustomerForId(5, 5);

    assertNotNull(result);
    assertEquals(5, result.getId());
  }

  @Test
  public void testRequireCustomerForIdDifferentCustomerThrowsForbidden() {
    Customer customer = new Customer("customer@mail.com", "password", "Cust");
    customer.setId(5);
    when(customerRepository.findById(5)).thenReturn(Optional.of(customer));

    ForbiddenException ex = assertThrows(ForbiddenException.class,
        () -> authorizationService.requireCustomerForId(5, 6));

    assertTrue(ex.getMessage().contains("not allowed"));
  }

  @Test
  public void testRequireEmployeeForIdSameEmployee() {
    Employee employee = new Employee("employee@mail.com", "password", "Emp");
    employee.setId(6);
    when(employeeRepository.findById(6)).thenReturn(Optional.of(employee));

    Employee result = authorizationService.requireEmployeeForId(6, 6);

    assertNotNull(result);
    assertEquals(6, result.getId());
  }

  @Test
  public void testRequireEmployeeForIdDifferentEmployeeThrowsForbidden() {
    Employee employee = new Employee("employee@mail.com", "password", "Emp");
    employee.setId(6);
    when(employeeRepository.findById(6)).thenReturn(Optional.of(employee));

    ForbiddenException ex = assertThrows(ForbiddenException.class,
        () -> authorizationService.requireEmployeeForId(6, 7));

    assertTrue(ex.getMessage().contains("not allowed"));
  }

  @Test
  public void testRequireManagerForIdSameManager() {
    Manager manager = new Manager("manager@mail.com", "password", "Boss");
    manager.setId(8);
    when(managerRepository.findById(8)).thenReturn(Optional.of(manager));

    Manager result = authorizationService.requireManagerForId(8, 8);

    assertNotNull(result);
    assertEquals(8, result.getId());
  }

  @Test
  public void testRequireManagerForIdDifferentManagerThrowsForbidden() {
    Manager manager = new Manager("manager@mail.com", "password", "Boss");
    manager.setId(8);
    when(managerRepository.findById(8)).thenReturn(Optional.of(manager));

    ForbiddenException ex = assertThrows(ForbiddenException.class,
        () -> authorizationService.requireManagerForId(8, 9));

    assertTrue(ex.getMessage().contains("not allowed"));
  }

  @Test
  public void testRequireAnyAccountFindsCustomerFirst() {
    Customer customer = new Customer("customer@mail.com", "password", "Cust");
    when(customerRepository.findById(10)).thenReturn(Optional.of(customer));

    var account = authorizationService.requireAnyAccount(10);

    assertNotNull(account);
    assertEquals("customer@mail.com", account.getEmail());
    verify(customerRepository).findById(10);
    verifyNoInteractions(employeeRepository, managerRepository);
  }

  @Test
  public void testRequireAnyAccountFallsBackToEmployeeThenManager() {
    when(customerRepository.findById(11)).thenReturn(Optional.empty());

    Employee employee = new Employee("employee@mail.com", "password", "Emp");
    when(employeeRepository.findById(11)).thenReturn(Optional.of(employee));

    var account = authorizationService.requireAnyAccount(11);

    assertNotNull(account);
    assertEquals("employee@mail.com", account.getEmail());
    verify(customerRepository).findById(11);
    verify(employeeRepository).findById(11);
    verify(managerRepository, never()).findById(anyInt());
  }

  @Test
  public void testRequireAnyAccountFallsBackToManager() {
    when(customerRepository.findById(13)).thenReturn(Optional.empty());
    when(employeeRepository.findById(13)).thenReturn(Optional.empty());

    Manager manager = new Manager("manager@mail.com", "password", "Boss");
    when(managerRepository.findById(13)).thenReturn(Optional.of(manager));

    var account = authorizationService.requireAnyAccount(13);

    assertNotNull(account);
    assertEquals("manager@mail.com", account.getEmail());
    verify(customerRepository).findById(13);
    verify(employeeRepository).findById(13);
    verify(managerRepository).findById(13);
  }

  @Test
  public void testRequireAnyAccountNoAccountThrowsUnauthorized() {
    when(customerRepository.findById(12)).thenReturn(Optional.empty());
    when(employeeRepository.findById(12)).thenReturn(Optional.empty());
    when(managerRepository.findById(12)).thenReturn(Optional.empty());

    UnauthorizedException ex = assertThrows(UnauthorizedException.class,
        () -> authorizationService.requireAnyAccount(12));

    assertTrue(ex.getMessage().contains("Account with id 12"));
  }
}
