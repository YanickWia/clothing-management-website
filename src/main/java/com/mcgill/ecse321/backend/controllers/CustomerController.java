package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.AddressRequestDto;
import com.mcgill.ecse321.backend.dto.requests.CustomerRequestDto;
import com.mcgill.ecse321.backend.dto.requests.CustomerUpdateDto;
import com.mcgill.ecse321.backend.dto.response.AddressDto;
import com.mcgill.ecse321.backend.dto.response.CustomerDto;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.services.CustomerService;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

  @Autowired
  private CustomerService customerService;

  @Autowired
  private AuthorizationService authorizationService;

  @PostMapping
  public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerRequestDto request) {
    Customer customer = customerService.createCustomer(
        request.getEmail(),
        request.getPassword(),
        request.getName(),
        request.getStreet(),
        request.getCity(),
        request.getPostalCode(),
        request.getCountry()
    );
    return new ResponseEntity<>(convertToDto(customer), HttpStatus.CREATED);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CustomerDto> getCustomer(@PathVariable int id,
                                                 @RequestParam("requesterId") int requesterId) {
    authorizationService.requireCustomerForId(requesterId, id);
    Customer customer = customerService.getCustomerById(id);
    return ResponseEntity.ok(convertToDto(customer));
  }

  @GetMapping
  public ResponseEntity<List<CustomerDto>> getAllCustomers(@RequestParam("requesterId") int requesterId) {
    // Only managers are allowed to list all customers
    authorizationService.requireManager(requesterId);

    List<CustomerDto> customers = customerService.getAllCustomers()
        .stream()
        .map(this::convertToDto)
        .collect(Collectors.toList());
    return ResponseEntity.ok(customers);
  }

  @PutMapping("/{id}")
  public ResponseEntity<CustomerDto> updateCustomer(@PathVariable int id,
                                                    @RequestParam("requesterId") int requesterId,
                                                    @Valid @RequestBody CustomerUpdateDto request) {
    authorizationService.requireCustomerForId(requesterId, id);

    Customer customer = customerService.updateCustomer(
        id, request.getEmail(), request.getName(), request.getPassword());
    return ResponseEntity.ok(convertToDto(customer));
  }

  @PutMapping("/{id}/address")
  public ResponseEntity<CustomerDto> updateCustomerAddress(@PathVariable int id,
                                                           @RequestParam("requesterId") int requesterId,
                                                           @Valid @RequestBody AddressRequestDto addressDto) {
    authorizationService.requireCustomerForId(requesterId, id);

    Customer customer = customerService.updateCustomerAddress(
        id, addressDto.getStreet(), addressDto.getCity(),
        addressDto.getPostalCode(), addressDto.getCountry());
    return ResponseEntity.ok(convertToDto(customer));
  }

  @PostMapping("/{id}/loyaltyAccount")
  public ResponseEntity<CustomerDto> createLoyaltyAccount(@PathVariable int id,
                                                          @RequestParam("requesterId") int requesterId) {
    authorizationService.requireCustomerForId(requesterId, id);

    Customer customer = customerService.createLoyaltyAccount(id);
    return ResponseEntity.ok(convertToDto(customer));
  }

  @DeleteMapping("/{id}/loyaltyAccount")
  public ResponseEntity<CustomerDto> deleteLoyaltyAccount(@PathVariable int id,
                                                          @RequestParam("requesterId") int requesterId) {
    authorizationService.requireCustomerForId(requesterId, id);

    Customer customer = customerService.deleteLoyaltyAccount(id);
    return ResponseEntity.ok(convertToDto(customer));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCustomer(@PathVariable int id,
                                             @RequestParam("requesterId") int requesterId) {
    // A customer can delete their own account; managers can delete any.
    if (requesterId == id) {
      authorizationService.requireCustomerForId(requesterId, id);
    } else {
      authorizationService.requireManager(requesterId);
    }

    customerService.deleteCustomer(id);
    return ResponseEntity.noContent().build();
  }

  private CustomerDto convertToDto(Customer customer) {
    AddressDto addressDto = null;

    if (customer.getAddress() != null) {
      addressDto = new AddressDto(
          customer.getAddress().getId(),
          customer.getAddress().getStreet(),
          customer.getAddress().getCity(),
          customer.getAddress().getPostalCode(),
          customer.getAddress().getCountry()
      );
    }
    Integer loyaltyPoints = customer.getLoyaltyAccount() != null
        ? customer.getLoyaltyAccount().getPoints() : null;

    return new CustomerDto(
        customer.getId(),
        customer.getEmail(),
        customer.getName(),
        addressDto,
        loyaltyPoints
    );
  }
}