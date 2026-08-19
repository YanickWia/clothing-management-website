package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class EmployeeService {

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private AccountValidationService accountValidationService;


  @Transactional
  public Employee createEmployee(String email, String password, String name) {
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

    Employee employee = new Employee(email, password, name);
    return Objects.requireNonNull(employeeRepository.save(employee));
  }

  @Transactional(readOnly = true)
  public Employee getEmployeeById(int id) {
    return employeeRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
  }

  @Transactional(readOnly = true)
  public List<Employee> getAllEmployees() {
    return (List<Employee>) employeeRepository.findAll();
  }

  @Transactional
  public Employee updateEmployee(int id, String email, String name, String password) {
    Employee employee = getEmployeeById(id);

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

    if (!email.equals(employee.getEmail()) && !accountValidationService.checkEmailUniqueness(email)) {
      throw new BusinessRuleViolationException("Email already in use");
    }

    employee.setEmail(email);
    employee.setName(name);
    employee.setPassword(password);
    return Objects.requireNonNull(employeeRepository.save(employee));
  }

  @Transactional
  public void deleteEmployee(int id) {
    if (!employeeRepository.existsById(id)) {
      throw new ResourceNotFoundException("Employee not found with id: " + id);
    }
    employeeRepository.deleteById(id);
  }
}