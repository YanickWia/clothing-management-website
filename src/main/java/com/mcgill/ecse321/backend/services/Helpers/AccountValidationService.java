package com.mcgill.ecse321.backend.services.Helpers;

import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.EmployeeRepository;
import com.mcgill.ecse321.backend.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountValidationService {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private ManagerRepository managerRepository;

  public boolean checkEmailUniqueness(String email){
    if (customerRepository.existsByEmail(email) || employeeRepository.existsByEmail(email) || managerRepository.existsByEmail(email)) {
      return false;
    }
    return true;
  }

}
