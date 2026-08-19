package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.OrderItem;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OrderItemRepository extends CrudRepository<OrderItem, Integer> {
    List<OrderItem> findByProductId(int productId);
}
