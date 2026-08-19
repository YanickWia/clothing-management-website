package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Manager;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ManagerRepository extends CrudRepository<Manager, Integer> {
  Boolean existsByEmail(String email);
  Optional<Manager> findByEmail(String email);
}
