package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Product;
import org.springframework.data.repository.CrudRepository;

public interface ProductRepository extends CrudRepository<Product, Integer> {

   Product findByName(String name);
}
