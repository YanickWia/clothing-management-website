package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.UnauthorizedException;
import com.mcgill.ecse321.backend.model.Account;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private ManagerRepository managerRepository;

  @Transactional(readOnly = true)
  public Account login(String email, String password) {
    String trimmedEmail = email.trim();
    String trimmedPassword = password.trim();

    Manager manager = managerRepository.findByEmail(trimmedEmail).orElse(null);
    if (manager != null) {
      validatePassword(manager, trimmedPassword);
      return manager;
    }

    Employee employee = employeeRepository.findByEmail(trimmedEmail).orElse(null);
    if (employee != null) {
      validatePassword(employee, trimmedPassword);
      return employee;
    }

    Customer customer = customerRepository.findByEmail(trimmedEmail).orElse(null);
    if (customer != null) {
      validatePassword(customer, trimmedPassword);
      return customer;
    }

    throw new UnauthorizedException("Invalid email or password.");
  }

  public String getRole(Account account) {
    if (account instanceof Manager) {
      return "MANAGER";
    }
    if (account instanceof Employee) {
      return "EMPLOYEE";
    }
    if (account instanceof Customer) {
      return "CUSTOMER";
    }
    return "ACCOUNT";
  }

  private void validatePassword(Account account, String password) {
    if (!account.getPassword().equals(password)) {
      throw new UnauthorizedException("Invalid email or password.");
    }
  }
}