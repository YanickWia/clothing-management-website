package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.ShoppingCart;
import org.springframework.data.repository.CrudRepository;

public interface ShoppingCartRepository extends CrudRepository<ShoppingCart, Integer> {
}
