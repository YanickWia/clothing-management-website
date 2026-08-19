package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;


@SpringBootTest
public class ManagerServiceUnitTests {

  @Mock
  private ManagerRepository managerRepository;

  @Mock
  private AccountValidationService accountValidationService;

  @InjectMocks
  private ManagerService managerService;


  @Test
  public void testCreateValidManager() {
    String email = "manager@email.com";
    String password = "password123";
    String name = "Hamza";

    Manager manager = new Manager(email, password, name);
    when(managerRepository.existsByEmail(email)).thenReturn(false);
    when(managerRepository.save(any(Manager.class))).thenReturn(manager);
    when(accountValidationService.checkEmailUniqueness(email)).thenReturn(true);

    Manager created = managerService.createManager(email, password, name);

    assertNotNull(created);
    assertEquals(email, created.getEmail());
    assertEquals(password, created.getPassword());
    assertEquals(name, created.getName());

    verify(managerRepository, times(1)).save(any(Manager.class));

  }

  @Test
  public void testCreateManagerWhenOneAlreadyExists() {
    String email = "newmanager@mail.com";
    String password = "password123";
    String name = "Another";

    when(managerRepository.count()).thenReturn(1L);
    when(accountValidationService.checkEmailUniqueness(email)).thenReturn(true);

    BusinessRuleViolationException exception = assertThrows(
        BusinessRuleViolationException.class,
        () -> managerService.createManager(email, password, name)
    );

    assertEquals("A manager already exists", exception.getMessage());
    verify(managerRepository, never()).save(any());
  }

  @Test
  public void testCreateManagerEmailAlreadyExists() {

    String email = "manager@mail.com";
    String password = "password123";
    String name = "Hamza";

    when(managerRepository.existsByEmail(email)).thenReturn(true);
    when(accountValidationService.checkEmailUniqueness(email)).thenReturn(false);

    BusinessRuleViolationException exception = assertThrows(
      BusinessRuleViolationException.class,
        () -> managerService.createManager(email, password, name)
    );

    assertEquals("Email already in use", exception.getMessage());

    verify(managerRepository, never()).save(any());
  }

  @Test
  public void testHasAnyManagers() {
    when(managerRepository.count()).thenReturn(1L);

    boolean hasManagers = managerService.hasAnyManagers();

    assertTrue(hasManagers);
    verify(managerRepository, times(1)).count();
  }

  @Test
  public void testGetManagerByValidId() {

    Manager manager = new Manager("manager@mail.com", "password", "Hamza");
    Integer id = manager.getId();

    when(managerRepository.findById(id)).thenReturn(java.util.Optional.of(manager));

    Manager found = managerService.getManagerById(id);

    assertNotNull(found);
    assertEquals(id, found.getId());
    assertEquals("manager@mail.com", found.getEmail());
    assertEquals("Hamza", found.getName());
  }

  @Test
  public void testGetManagerByInvalidId() {

    int id = 10;

    when(managerRepository.findById(id)).thenReturn(java.util.Optional.empty());

    ResourceNotFoundException exception = assertThrows(
      ResourceNotFoundException.class,
        () -> managerService.getManagerById(id)
    );

    assertEquals("Manager not found with id: " + id, exception.getMessage());
  }

  @Test
  public void testDeleteManagerInvalidId() {

    int id = 5;

    when(managerRepository.existsById(id)).thenReturn(false);

    ResourceNotFoundException exception = assertThrows(
      ResourceNotFoundException.class,
        () -> managerService.deleteManager(id)
    );

    assertEquals("Manager not found with id: " + id, exception.getMessage());
    verify(managerRepository, never()).deleteById(any());
  }


}
