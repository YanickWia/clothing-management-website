package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ManagerService {

  @Autowired
  private ManagerRepository managerRepository;

  @Autowired
  private AccountValidationService accountValidationService;

  @Transactional
  public Manager createManager(String email, String password, String name) {
    if (hasAnyManagers()) {
      throw new BusinessRuleViolationException("A manager already exists");
    }

    if (email == null || email.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Email cannot be empty");
    }
    if (password == null || password.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Password cannot be empty");
    }
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Name cannot be empty");
    }

    email = email.trim();
    password = password.trim();
    name = name.trim();

    if (!accountValidationService.checkEmailUniqueness(email)) {
      throw new BusinessRuleViolationException("Email already in use");
    }

    Manager manager = new Manager(email, password, name);
    return Objects.requireNonNull(managerRepository.save(manager));
  }

  @Transactional(readOnly = true)
  public Manager getManagerById(int id) {
    return managerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Manager not found with id: " + id));
  }

  @Transactional(readOnly = true)
  public List<Manager> getAllManagers() {
    return (List<Manager>) managerRepository.findAll();
  }

  @Transactional(readOnly = true)
  public boolean hasAnyManagers() {
    return managerRepository.count() > 0;
  }

  @Transactional
  public Manager updateManager(int id, String email, String name, String password) {
    Manager manager = getManagerById(id);

    if (email == null || email.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Email cannot be empty");
    }
    if (password == null || password.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Password cannot be empty");
    }
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessRuleViolationException("Name cannot be empty");
    }

    email = email.trim();
    name = name.trim();
    password = password.trim();

    if (!email.equals(manager.getEmail()) && !accountValidationService.checkEmailUniqueness(email)) {
      throw new BusinessRuleViolationException("Email already in use");
    }

    manager.setEmail(email);
    manager.setName(name);
    manager.setPassword(password);

    return Objects.requireNonNull(managerRepository.save(manager));

  }

  @Transactional
  public void deleteManager(int id) {
    if (!managerRepository.existsById(id)) {
      throw new ResourceNotFoundException("Manager not found with id: " + id);
    }
    managerRepository.deleteById(id);
  }
}