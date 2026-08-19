package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.OrderRequestDto;
import com.mcgill.ecse321.backend.dto.requests.OrderStatusUpdateRequestDto;
import com.mcgill.ecse321.backend.dto.response.OrderResponseDto;
import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ForbiddenException;
import com.mcgill.ecse321.backend.exception.UnauthorizedException;
import com.mcgill.ecse321.backend.model.Account;
import com.mcgill.ecse321.backend.model.Employee;
import com.mcgill.ecse321.backend.model.Manager;
import com.mcgill.ecse321.backend.model.Order;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import com.mcgill.ecse321.backend.services.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController()
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService oService;

    @Autowired
    private AuthorizationService authorizationService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@RequestParam int requesterId,
                                                        @Valid @RequestBody OrderRequestDto order){
            // Only the customer themselves can place an order
            authorizationService.requireCustomerForId(requesterId, order.getCustomerID());

            Order createdOrder = oService.placeOrder(
                order.getCustomerID(),
                order.getDeliveryDate(),
                order.getLoyaltyPointsToRedeem()
            );
            URI location = URI.create("/api/orders/" + createdOrder.getId());

        return ResponseEntity.created(location).body(new OrderResponseDto(createdOrder));
    }

    // Manager and employee: view all orders from all customers
    @GetMapping("/all")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders(@RequestParam int requesterId) {
        Account account = authorizationService.requireAnyAccount(requesterId);
        if (!(account instanceof Manager) && !(account instanceof Employee)) {
            throw new ForbiddenException("Only employees or managers can access all orders.");
        }

        List<Order> orders = oService.getAllOrders();
        List<OrderResponseDto> orderDTOs = new ArrayList<>(orders.size());
        for (Order o : orders) {
            orderDTOs.add(new OrderResponseDto(o));
        }
        return ResponseEntity.ok(orderDTOs);
    }

    // Employee-only: view all orders that need preparation (Pending)
    @GetMapping("/pending")
    public ResponseEntity<List<OrderResponseDto>> getPendingOrders(@RequestParam int requesterId) {
        authorizationService.requireEmployee(requesterId);

        List<Order> orders = oService.getOrdersByStatus(Order.OrderStatus.Pending);
        List<OrderResponseDto> orderDTOs = new ArrayList<>(orders.size());
        for (Order o : orders) {
            orderDTOs.add(new OrderResponseDto(o));
        }
        return ResponseEntity.ok(orderDTOs);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponseDto>> getCustomerOrders(@RequestParam int requesterId,
                                                                    @PathVariable int customerId){
        // Customer can view their own orders; any employee or manager can
        Account account = authorizationService.requireAnyAccount(requesterId);
        if (!(account instanceof Employee) && !(account instanceof Manager)) {
            authorizationService.requireCustomerForId(requesterId, customerId);
        }

        List<Order> orders = oService.getOrdersByCustomer(customerId);

        List<OrderResponseDto> orderDTOs = new ArrayList<>(orders.size());

        for (Order o: orders)
            orderDTOs.add(new OrderResponseDto(o));

        return ResponseEntity.ok(orderDTOs);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDto> serveOrderById(@RequestParam int requesterId,
                                                           @PathVariable int orderId){

        Order order = oService.getOrderById(orderId);
        int customerId = order.getCustomer().getId();

        // Employee or manager can view any order; otherwise only the owning customer can
        Account account = authorizationService.requireAnyAccount(requesterId);
        if (!(account instanceof Employee) && !(account instanceof Manager)) {
            authorizationService.requireCustomerForId(requesterId, customerId);
        }

        return ResponseEntity.ok(new OrderResponseDto(order));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@RequestParam int requesterId,
                                            @PathVariable int orderId){
        Order order = oService.getOrderById(orderId);
        Account account = authorizationService.requireAnyAccount(requesterId);

        if (account instanceof Employee || account instanceof Manager) {
            oService.cancelOrder(orderId);
            return ResponseEntity.ok().build();
        }

        authorizationService.requireCustomerForId(requesterId, order.getCustomer().getId());
        oService.cancelOrder(orderId);
        return ResponseEntity.ok().build();
    }

    // Employee-only: update the status of an order during preparation and delivery
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(@RequestParam int requesterId,
                                                              @PathVariable int orderId,
                                                              @Valid @RequestBody OrderStatusUpdateRequestDto request) {
        authorizationService.requireEmployee(requesterId);

        OrderStatusUpdateRequestDto.Status dtoStatus = request.getStatus();
        if (dtoStatus != OrderStatusUpdateRequestDto.Status.PREPARED) {
            throw new BusinessRuleViolationException("Employees can only mark orders as PREPARED.");
        }
        Order.OrderStatus newStatus = mapToDomainStatus(dtoStatus);

        Order updated = oService.updateOrderStatus(orderId, newStatus);
        return ResponseEntity.ok(new OrderResponseDto(updated));
    }

    private Order.OrderStatus mapToDomainStatus(OrderStatusUpdateRequestDto.Status status) {
        return switch (status) {
            case PENDING -> Order.OrderStatus.Pending;
            case PREPARED -> Order.OrderStatus.Prepared;
            case DELIVERED -> Order.OrderStatus.Delivered;
        };
    }
}
