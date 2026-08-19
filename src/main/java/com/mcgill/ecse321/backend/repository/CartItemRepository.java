package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.CartItem;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface CartItemRepository extends CrudRepository<CartItem, Integer> {
    List<CartItem> findByProductId(int productId);
}
