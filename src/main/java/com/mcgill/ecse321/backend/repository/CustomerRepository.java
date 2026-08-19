package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Employee;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends CrudRepository<Customer, Integer> {
  boolean existsByEmail(String email);
  Optional<Customer> findByEmail(String email);
  List<Customer> findByLoyaltyAccount_Id(int loyaltyAccountId);
}
