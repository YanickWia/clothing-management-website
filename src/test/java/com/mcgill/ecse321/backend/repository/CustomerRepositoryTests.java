package com.mcgill.ecse321.backend.repository;

// Import model classes being tested
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Address;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.model.Order;

// Needed for keeping Hibernate session open in lazy-loading test
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the CustomerRepository.
 *
 * This class verifies:
 *  - Basic CRUD operations for Customer
 *  - Persistence of attributes
 *  - Correct handling of JPA associations
 *  - Cascade behavior for related entities
 */
@SpringBootTest
public class CustomerRepositoryTests {

    // Inject repository beans to interact with the database
    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private LoyaltyAccountRepository loyaltyAccountRepository;

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Cleans the database after each test to ensure
     * test isolation and prevent cross-test contamination.
     */
    @AfterEach
    public void tearDown() {
        customerRepository.deleteAll();
        addressRepository.deleteAll();
        shoppingCartRepository.deleteAll();
        loyaltyAccountRepository.deleteAll();
        orderRepository.deleteAll();
    }

    /**
     * Tests basic CREATE and READ functionality.
     * Verifies that a Customer can be saved and retrieved by ID.
     */
    @Test
    public void testPersistAndLoadCustomers() {

        Customer customer = new Customer();
        customer.setEmail("someone@gmail.com");
        customer.setName("Someone Someone");
        customer.setPassword("aBadPassword$24");

        // Persist customer
        customer = customerRepository.save(customer);
        int customerId = customer.getId();

        // Retrieve from database
        Customer loadedCustomer = customerRepository.findById(customerId).orElse(null);

        // Verify persistence
        assert loadedCustomer != null;
        assert loadedCustomer.getId() == customerId;
    }

    /**
     * Tests CREATE and READ with attribute verification.
     * Ensures that all primitive attributes are correctly stored and retrieved.
     */
    @Test
    public void testPersistAndLoadCustomersWithAttributes() {
        Customer customer = new Customer();
        customer.setEmail("someone@gmail.com");
        customer.setName("Someone Someone");
        customer.setPassword("aBadPassword$24");

        customer = customerRepository.save(customer);
        int customerId = customer.getId();

        Customer loadedCustomer = customerRepository.findById(customerId).orElse(null);

        // Verify attribute persistence
        assert loadedCustomer != null;
        assert loadedCustomer.getEmail().equals("someone@gmail.com");
        assert loadedCustomer.getName().equals("Someone Someone");
        assert loadedCustomer.getPassword().equals("aBadPassword$24");
    }

    /**
     * Tests DELETE functionality.
     * Ensures that a Customer can be removed from the database.
     */
    @Test
    public void testDeleteCustomers(){
        Customer customer = new Customer();
        customer.setEmail("someone@gmail.com");
        customer.setName("Someone Someone");
        customer.setPassword("aBadPassword$24");

        customer = customerRepository.save(customer);
        int customerId = customer.getId();

        // Delete by ID
        customerRepository.deleteById(customerId);

        // Verify deletion
        assert customerRepository.findById(customerId).isEmpty();
    }

    /**
     * Tests the OneToOne association between Customer and Address.
     *
     * Verifies:
     *  - Cascade persistence
     *  - Foreign key creation
     *  - Correct attribute storage of Address
     */
    @Test
    public void testCustomerAddressAssociation() {
        Customer customer = new Customer("email@test.com", "pass", "Name");
        Address address = new Address("Sherbrooke", "Montreal", "H3A", "Canada");

        // Attach association
        customer.setAddress(address);

        customer = customerRepository.save(customer);
        int id = customer.getId();

        Customer loaded = customerRepository.findById(id).orElse(null);

        // Verify association and attributes
        assertNotNull(loaded);
        assertNotNull(loaded.getAddress());
        assertEquals("Sherbrooke", loaded.getAddress().getStreet());
        assertEquals("Montreal", loaded.getAddress().getCity());
        assertEquals("H3A", loaded.getAddress().getPostalCode());
        assertEquals("Canada", loaded.getAddress().getCountry());
    }

    /**
     * Tests the OneToOne association between Customer and ShoppingCart.
     *
     * Verifies:
     *  - Cascade persistence
     *  - That the persisted cart has a generated ID
     */
    @Test
    public void testCustomerShoppingCartAssociation() {
        Customer customer = new Customer("email@test.com", "pass", "Name");
        ShoppingCart cart = new ShoppingCart();

        customer.setCart(cart);

        customer = customerRepository.save(customer);
        int cartId = customer.getCart().getId();
        int id = customer.getId();

        Customer loaded = customerRepository.findById(id).orElse(null);

        // Verify association
        assertNotNull(loaded);
        assertNotNull(loaded.getCart());
        assertEquals(cartId, loaded.getCart().getId());
    }

    /**
     * Tests the optional OneToOne association between Customer and LoyaltyAccount.
     *
     * Verifies:
     *  - Cascade persistence
     *  - Attribute correctness (points value)
     */
    @Test
    public void testCustomerLoyaltyAccountAssociation() {
        Customer customer = new Customer("email@test.com", "pass", "Name");
        LoyaltyAccount account = new LoyaltyAccount(25);

        customer.setLoyaltyAccount(account);

        customer = customerRepository.save(customer);
        int id = customer.getId();

        Customer loaded = customerRepository.findById(id).orElse(null);

        // Verify association and attribute
        assertNotNull(loaded);
        assertNotNull(loaded.getLoyaltyAccount());
        assertEquals(25, loaded.getLoyaltyAccount().getPoints());
    }

    /**
     * Tests the OneToMany association between Customer and Order.
     *
     * Important:
     *  - Order is the owning side of the relationship.
     *  - Both sides must be set before persistence.
     *  - @Transactional is required because OneToMany defaults to LAZY fetch.
     *
     * Verifies:
     *  - Cascade persistence
     *  - Correct list size
     *  - Proper foreign key ownership
     */
    @Test
    @Transactional
    public void testCustomerOrdersAssociation() {
        Customer customer = new Customer("email@test.com", "pass", "Name");
        Order order = new Order();

        // Set both sides of bidirectional relationship
        order.setCustomer(customer);
        customer.getOrders().add(order);

        customer = customerRepository.save(customer);
        int id = customer.getId();

        Customer loaded = customerRepository.findById(id).orElse(null);

        // Verify association and ownership
        assertNotNull(loaded);
        assertEquals(1, loaded.getOrders().size());
        Order loadedOrder = loaded.getOrders().getFirst();
        assertEquals(customer.getId(), loadedOrder.getCustomer().getId());
    }
}
