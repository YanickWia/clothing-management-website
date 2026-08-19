package com.mcgill.ecse321.backend.services.Helpers;

import com.mcgill.ecse321.backend.exception.ForbiddenException;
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

@Service
public class AuthorizationService {

  private final CustomerRepository customerRepository;
  private final EmployeeRepository employeeRepository;
  private final ManagerRepository managerRepository;

  @Autowired
  public AuthorizationService(CustomerRepository customerRepository,
                              EmployeeRepository employeeRepository,
                              ManagerRepository managerRepository) {
    this.customerRepository = customerRepository;
    this.employeeRepository = employeeRepository;
    this.managerRepository = managerRepository;
  }

  /**
   * Ensures that the requester of a api endpoint exists and is a Manager.
   * Throws UnauthorizedException if no matching manager account is found.
   */
  public Manager requireManager(int requesterId) {
    return managerRepository.findById(requesterId)
        .orElseThrow(() -> {
          if (employeeRepository.existsById(requesterId) || customerRepository.existsById(requesterId)) {
            return new UnauthorizedException("Account with id " + requesterId + " is not a manager.");
          }
          return new UnauthorizedException("Manager with id " + requesterId + " does not exist.");
        });
  }

  /**
   * Ensures that the requester exists and is an Employee.
   * Throws UnauthorizedException if no matching employee account is found.
   */
  public Employee requireEmployee(int requesterId) {
    return employeeRepository.findById(requesterId)
        .orElseThrow(() -> {
          if (managerRepository.existsById(requesterId) || customerRepository.existsById(requesterId)) {
            return new UnauthorizedException("Account with id " + requesterId + " is not an employee.");
          }
          return new UnauthorizedException("Employee with id " + requesterId + " does not exist.");
        });
  }

  /**
   * Ensures that the requester exists and is a Customer.
   * Throws UnauthorizedException if no matching customer account is found.
   */
  public Customer requireCustomer(int requesterId) {
    return customerRepository.findById(requesterId)
        .orElseThrow(() -> {
          if (managerRepository.existsById(requesterId) || employeeRepository.existsById(requesterId)) {
            return new UnauthorizedException("Account with id " + requesterId + " is not a customer.");
          }
          return new UnauthorizedException("Customer with id " + requesterId + " does not exist.");
        });
  }

  /**
   * Ensures that the requester is a Customer and that their id matches the
   * target customer id for the resource being accessed. If the requester
   * does not exist as a customer, an UnauthorizedException is thrown. If the
   * requester exists but is trying to access another customer's resources,
   * a ForbiddenException is thrown.
   */
  public Customer requireCustomerForId(int requesterId, int customerId) {
    Customer customer = requireCustomer(requesterId);
    if (customer.getId() != customerId) {
      throw new ForbiddenException(
          "Customer " + requesterId + " is not allowed to access customer " + customerId + " resources.");
    }
    return customer;
  }

  /**
   * Ensures that the requester is an Employee and that their id matches the
   * target employee id for the resource being accessed.
   */
  public Employee requireEmployeeForId(int requesterId, int employeeId) {
    Employee employee = requireEmployee(requesterId);
    if (employee.getId() != employeeId) {
      throw new ForbiddenException(
          "Employee " + requesterId + " is not allowed to access employee " + employeeId + " resources.");
    }
    return employee;
  }

  /**
   * Ensures that the requester is a Manager and that their id matches the
   * target manager id for the resource being accessed.
   */
  public Manager requireManagerForId(int requesterId, int managerId) {
    Manager manager = requireManager(requesterId);
    if (manager.getId() != managerId) {
      throw new ForbiddenException(
          "Manager " + requesterId + " is not allowed to access manager " + managerId + " resources.");
    }
    return manager;
  }

  /**
   * Ensures that there is some account (Customer, Employee, or Manager)
   * corresponding to requesterId. This is useful for endpoints where any
   * authenticated account is allowed regardless of role.
   *
   * Throws UnauthorizedException if no account of any type is found.
   */
  public Account requireAnyAccount(int requesterId) {
    return customerRepository.findById(requesterId)
        .<Account>map(c -> c)
        .orElseGet(() -> employeeRepository.findById(requesterId)
            .<Account>map(e -> e)
            .orElseGet(() -> managerRepository.findById(requesterId)
                .<Account>map(m -> m)
                .orElseThrow(() -> new UnauthorizedException(
                    "Account with id " + requesterId + " does not exist."))));
  }
}
