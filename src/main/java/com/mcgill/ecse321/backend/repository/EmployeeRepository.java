package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Employee;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface EmployeeRepository extends CrudRepository<Employee, Integer> {
  Boolean existsByEmail(String email);
  Optional<Employee> findByEmail(String email);
}
