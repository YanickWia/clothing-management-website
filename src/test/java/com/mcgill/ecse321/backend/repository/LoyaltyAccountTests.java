package com.mcgill.ecse321.backend.repository;


import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class LoyaltyAccountTests {

  @Autowired
  private LoyaltyAccountRepository loyaltyAccountRepository;

  @Autowired
  private CustomerRepository customerRepository;

  @AfterEach
  public void clearDatabase() {
    // Customer must be deleted first because it holds the foreign key to LoyaltyAccount
    customerRepository.deleteAll();
    loyaltyAccountRepository.deleteAll();
  }

  @Test
  public void testPersistAndLoadLoyaltyAccount() {
    //  Arrange: Create a new loyalty account
    int initialPoints = 500;
    LoyaltyAccount loyaltyAccount = new LoyaltyAccount(initialPoints);

    //  Act: Save it to the database
    loyaltyAccount = loyaltyAccountRepository.save(loyaltyAccount);
    int id = loyaltyAccount.getId();

    //  Assert: Retrieve it and check if data matches
    LoyaltyAccount loyaltyAccountFromDb = loyaltyAccountRepository.findById(id).orElse(null);

    assertNotNull(loyaltyAccountFromDb, "LoyaltyAccount should be saved in the database");
    assertEquals(initialPoints, loyaltyAccountFromDb.getPoints());
    assertEquals(id, loyaltyAccountFromDb.getId());
  }

  @Test
  public void testUpdateLoyaltyAccountPoints() {
    // 1. Arrange: Create and save an initial account
    LoyaltyAccount loyaltyAccount = new LoyaltyAccount(100);
    loyaltyAccount = loyaltyAccountRepository.save(loyaltyAccount);
    int id = loyaltyAccount.getId();

    // 2. Act: Update the points and save again
    loyaltyAccount.setPoints(250);
    loyaltyAccountRepository.save(loyaltyAccount);

    // 3. Assert: Fetch from DB and verify the update
    LoyaltyAccount updatedAccount = loyaltyAccountRepository.findById(id).orElse(null);

    assertNotNull(updatedAccount);
    assertEquals(250, updatedAccount.getPoints());
  }

  @Test
  public void testDeleteLoyaltyAccount() {
    // 1. Arrange: Create and save an account
    LoyaltyAccount loyaltyAccount = new LoyaltyAccount(1000);
    loyaltyAccount = loyaltyAccountRepository.save(loyaltyAccount);
    int id = loyaltyAccount.getId();

    // 2. Act: Delete the account
    loyaltyAccountRepository.deleteById(id);

    // 3. Assert: Ensure it no longer exists
    LoyaltyAccount deletedAccount = loyaltyAccountRepository.findById(id).orElse(null);
    assertNull(deletedAccount, "LoyaltyAccount should be successfully deleted");
  }



  @Test
  public void testCustomerLoyaltyAccountAssociation() {
    // 1. Arrange: Create a Loyalty Account and a Customer
    int points = 1500;
    LoyaltyAccount loyaltyAccount = new LoyaltyAccount(points);

    Customer customer = new Customer("test@mcgill.ca", "password123", "John Doe");
    customer.setLoyaltyAccount(loyaltyAccount); // Link them together

    // 2. Act: Save the customer
    customer = customerRepository.save(customer);

    int customerId = customer.getId();

    // 3. Assert: Retrieve customer and verify the associated loyalty account exists
    Customer customerFromDb = customerRepository.findById(customerId).orElse(null);

    assertNotNull(customerFromDb, "Customer should be found in DB");
    assertNotNull(customerFromDb.getLoyaltyAccount(), "Customer should have an associated LoyaltyAccount");
    assertEquals(points, customerFromDb.getLoyaltyAccount().getPoints(), "Loyalty points should match via cascade saving");
  }







}
