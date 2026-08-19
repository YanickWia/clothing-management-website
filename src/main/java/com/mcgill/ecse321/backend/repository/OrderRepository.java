package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Order;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OrderRepository extends CrudRepository<Order, Integer> {

    public List<Order> findByStatus(Order.OrderStatus status);

    public List<Order> findAll();

}
