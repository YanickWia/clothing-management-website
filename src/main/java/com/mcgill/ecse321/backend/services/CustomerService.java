package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Address;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.LoyaltyAccountRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private LoyaltyAccountRepository loyaltyAccountRepository;

  @Autowired
  private AccountValidationService accountValidationService;

  @Transactional
  public Customer createCustomer(String email, String password, String name, String street, String city, String postalCode, String country) {

    email = email.trim();
    password = password.trim();
    name = name.trim();
    street = street.trim();
    city = city.trim();
    postalCode = postalCode.trim();
    country = country.trim();

    if (!accountValidationService.checkEmailUniqueness(email)) {
      throw new BusinessRuleViolationException("Email already in use");
    }

    Customer customer = new Customer(email, password, name);
    Address address = new Address(street, city, postalCode, country);

    ShoppingCart cart = new ShoppingCart();
    customer.setCart(cart);
    customer.setAddress(address);

    return customerRepository.save(customer);
  }


  @Transactional
  public Customer getCustomerById(int id){
    return customerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
  }

  @Transactional
  public List<Customer> getAllCustomers(){
    List<Customer> customers = new ArrayList<>();
    customerRepository.findAll().forEach(customers::add);
    return customers;
  }

  @Transactional
  public Customer updateCustomer(int id, String email, String name, String password){
    Customer customer = getCustomerById(id);
    email = email.trim();
    password = password.trim();
    name = name.trim();

    if (!email.equals(customer.getEmail()) && !accountValidationService.checkEmailUniqueness(email)) {
      throw new BusinessRuleViolationException("Email already in use");
    }

    customer.setEmail(email);
    customer.setName(name);
    customer.setPassword(password);
    return customerRepository.save(customer);
  }

  @Transactional
  public Customer updateCustomerAddress(int customerId, String street, String city,
                                        String postalCode, String country) {
    Customer customer = getCustomerById(customerId);
    Address address = customer.getAddress();

    if (address == null) {
      address = new Address(street, city, postalCode, country);
      customer.setAddress(address);
    } else {
      address.setStreet(street.trim());
      address.setCity(city.trim());
      address.setPostalCode(postalCode.trim());
      address.setCountry(country.trim());
    }

    return customerRepository.save(customer);
  }

  @Transactional
  public void deleteCustomer(int id) {
    if (!customerRepository.existsById(id)) {
      throw new ResourceNotFoundException("Customer not found with id: " + id);
    }
    customerRepository.deleteById(id);
  }

  @Transactional
  public Customer createLoyaltyAccount(int customerId) {
    Customer customer = getCustomerById(customerId);
    if (customer.getLoyaltyAccount() != null) {
      throw new BusinessRuleViolationException("Customer already has a loyalty account.");
    }

    LoyaltyAccount loyaltyAccount = new LoyaltyAccount(0);
    customer.setLoyaltyAccount(loyaltyAccount);
    return customerRepository.save(customer);
  }

  @Transactional
  public Customer deleteLoyaltyAccount(int customerId) {
    Customer customer = getCustomerById(customerId);
    LoyaltyAccount loyaltyAccount = customer.getLoyaltyAccount();
    if (loyaltyAccount == null) {
      throw new BusinessRuleViolationException("Customer does not have a loyalty account.");
    }

    int loyaltyAccountId = loyaltyAccount.getId();
    customer.setLoyaltyAccount(null);
    customerRepository.save(customer);
    loyaltyAccountRepository.deleteById(loyaltyAccountId);
    return customer;
  }

}
