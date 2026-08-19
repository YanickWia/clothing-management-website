package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Address;
import com.mcgill.ecse321.backend.model.Customer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


/**
 * Tests for basic CRUD operations involving Address entities and their
 * relationship with Customer entities. These are simple repository
 * integration tests that use the Spring application context.
 *
 * Note: Tests intentionally use the real repositories (integration tests)
 * and clean up data after each test in `tearDown()` so tests remain
 * isolated from one another.
 */
@SpringBootTest
public class AddressRepositoryTests {

  // Repository used to persist and query Address entities during tests
  @Autowired
  private AddressRepository addressRepository;

  // Repository used to persist and query Customer entities; some tests
  // attach an Address to a Customer and save the Customer instead of
  // saving the Address directly.
  @Autowired
  private CustomerRepository customerRepository;


  /**
   * Clean up the repositories after each test to ensure a fresh state.
   * This deletes customers first because they may hold references to
   * addresses (depending on cascade settings), then deletes addresses.
   */
  @AfterEach
  public void tearDown() {
    customerRepository.deleteAll();
    addressRepository.deleteAll();
  }

  /**
   * Persist a minimal Address (only street set) and then load it back
   * by id to verify the persistence and retrieval work and the id is
   * assigned.
   */
  @Test
  public void testPersistAndLoadAddress() {
    Address address = new Address();
    address.setStreet("Sherbrooke St");

    address = addressRepository.save(address);
    int addressId = address.getId();

    Address loadedAddress = addressRepository.findById(addressId).orElse(null);

    assert loadedAddress != null;
    assert loadedAddress.getId() == addressId;
  }

  /**
   * Persist an Address with all attributes set and verify each field is
   * stored and retrieved correctly.
   */
  @Test
  public void testPersistAndLoadAddressWithAttributes() {
    // Create an Address with all fields set
    Address address = new Address();
    address.setStreet("Sherbrooke St");
    address.setCity("Montreal");
    address.setPostalCode("H3A 1G5");
    address.setCountry("Canada");

    // Save the Address and verify all fields are set correctly
    address = addressRepository.save(address);
    int addressId = address.getId();

    Address loadedAddress = addressRepository.findById(addressId).orElse(null);

    // Verify all fields are set correctly
    assert loadedAddress != null;
    assert loadedAddress.getStreet().equals("Sherbrooke St");
    assert loadedAddress.getCity().equals("Montreal");
    assert loadedAddress.getPostalCode().equals("H3A 1G5");
    assert loadedAddress.getCountry().equals("Canada");
  }

  /**
   * Test delete behavior: save an Address, delete it, and assert it can
   * no longer be retrieved from the repository. This makes the test a
   * complete delete verification and avoids unused-variable warnings.
   */
  @Test
  public void testDeleteAddress() {
    // Create an Address
    Address address = new Address();
    address.setStreet("Sherbrooke St");

    // save the Address and verify it can be retrieved
    address = addressRepository.save(address);
    int addressId = address.getId();

    // perform delete and verify it's removed
    addressRepository.deleteById(addressId);

    // verify it's no longer in the repository
    assert addressRepository.findById(addressId).isEmpty();
  }

  /**
   * Persist a Customer that has an associated Address (Address is set on
   * the Customer), save the Customer, and verify the Address can be
   * retrieved from the Address repository. This checks the relationship
   * wiring so that saving a Customer also persists the Address when
   * appropriate (based on cascade settings).
   */
  @Test
  public void testPersistAndLoadAddressWithCustomer() {
    // Create a Customer with an associated Address
    Address address = new Address();
    address.setStreet("Sherbrooke St");
    address.setCity("Montreal");
    address.setPostalCode("H3A 1G5");
    address.setCountry("Canada");

    // Save the Customer and verify the Address is associated with it
    Customer customer = new Customer("test@mcgill.ca", "password123", "John Doe");
    customer.setAddress(address);

    customer = customerRepository.save(customer);

    int addressId = customer.getAddress().getId();

    // Load the Address from the repository and verify it's associated with the Customer
    Address loadedAddress = addressRepository.findById(addressId).orElse(null);

    // Verify the Address is associated with the Customer
    assert loadedAddress != null;
    assert loadedAddress.getId() == addressId;
    assert loadedAddress.getStreet().equals("Sherbrooke St");
  }

}
