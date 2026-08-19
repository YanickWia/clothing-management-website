package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.LoyaltyAccountRepository;
import com.mcgill.ecse321.backend.services.Helpers.AccountValidationService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CustomerServiceUnitTests {

	@Mock
	private CustomerRepository customerRepository;

	@Mock
	private AccountValidationService accountValidationService;

	@Mock
	private LoyaltyAccountRepository loyaltyAccountRepository;

	@InjectMocks
	private CustomerService customerService;


	@Test
	public void testCreateValidCustomer() {
		String email = "Hamza@test.com";
		String password = "password";
		String name = "Hamza";
		String street = "123 Main St";
		String city = "Montreal";
		String postalCode = "H3A 1A1";
		String country = "Canada";

		when(accountValidationService.checkEmailUniqueness(email)).thenReturn(true);
		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer created = customerService.createCustomer(
				email, password, name, street, city, postalCode, country
		);

		assertNotNull(created);
		assertEquals(email, created.getEmail());
		assertEquals(password, created.getPassword());
		assertEquals(name, created.getName());
		assertNotNull(created.getAddress());
		assertNotNull(created.getCart());
		assertEquals(city, created.getAddress().getCity());
		verify(customerRepository, times(1)).save(any(Customer.class));
	}

	@Test
	public void testCreateCustomerDuplicateEmailThrows() {
		String email = "dupe@test.com";
		when(accountValidationService.checkEmailUniqueness(email)).thenReturn(false);

		BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
				customerService.createCustomer(
						email,
						"password",
						"Hamza",
						"123 Main St",
						"Montreal",
						"H3A 1A1",
						"Canada"
				)
		);

		assertEquals("Email already in use", ex.getMessage());
		verify(customerRepository, never()).save(any(Customer.class));
	}

	@Test
	public void testGetCustomerByInvalidIdThrows() {
		int id = 42;
		when(customerRepository.findById(id)).thenReturn(Optional.empty());

		ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
				customerService.getCustomerById(id)
		);

		assertEquals("Customer not found with id: 42", ex.getMessage());
	}

	@Test
	public void testUpdateCustomerToExistingEmailThrows() {

		int id = 1;
		Customer existingCustomer = new Customer("prev@test.com", "password", "Hamza");

		when(customerRepository.findById(id)).thenReturn(Optional.of(existingCustomer));
		when(accountValidationService.checkEmailUniqueness("taken@test.com")).thenReturn(false);

		BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
				customerService.updateCustomer(id, "taken@test.com", "Hamza", "password")
		);

		assertEquals("Email already in use", ex.getMessage());
		verify(customerRepository, never()).save(any(Customer.class));
	}

	@Test
	public void testDeleteCustomerValidId() {
		int id = 1;
		when(customerRepository.existsById(id)).thenReturn(true);

		customerService.deleteCustomer(id);

		verify(customerRepository, times(1)).deleteById(id);
	}

	@Test
	public void testCreateLoyaltyAccountForCustomer() {
		int id = 1;
		Customer customer = new Customer("customer@mail.com", "password", "Hamza");
		when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer updated = customerService.createLoyaltyAccount(id);

		assertNotNull(updated.getLoyaltyAccount());
		assertEquals(0, updated.getLoyaltyAccount().getPoints());
		verify(customerRepository, times(1)).save(any(Customer.class));
	}

	@Test
	public void testCreateLoyaltyAccountWhenAlreadyExistsThrows() {
		int id = 1;
		Customer customer = new Customer("customer@mail.com", "password", "Hamza");
		customer.setLoyaltyAccount(new LoyaltyAccount(25));
		when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

		BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
				customerService.createLoyaltyAccount(id)
		);

		assertEquals("Customer already has a loyalty account.", ex.getMessage());
		verify(customerRepository, never()).save(any(Customer.class));
	}

	@Test
	public void testDeleteLoyaltyAccountForCustomer() {
		int id = 1;
		LoyaltyAccount loyaltyAccount = new LoyaltyAccount(120);
		Customer customer = new Customer("customer@mail.com", "password", "Hamza");
		customer.setLoyaltyAccount(loyaltyAccount);
		when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer updated = customerService.deleteLoyaltyAccount(id);

		assertNull(updated.getLoyaltyAccount());
		verify(customerRepository, times(1)).save(any(Customer.class));
		verify(loyaltyAccountRepository, times(1)).deleteById(loyaltyAccount.getId());
	}

}
