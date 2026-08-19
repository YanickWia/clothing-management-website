package com.mcgill.ecse321.backend.controllers;


import com.mcgill.ecse321.backend.dto.LoyaltyAccountDto;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.LoyaltyAccountRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;


import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LoyaltyAccountControllerIntegrationTests {


    @Autowired
    private TestRestTemplate client;


    @Autowired
    private LoyaltyAccountRepository loyaltyAccountRepository;

    @Autowired
    private CustomerRepository customerRepository;


    private final int VALID_POINTS = 150;

    private LoyaltyAccountDto createLoyaltyAccount(int points) {
        LoyaltyAccountDto request = new LoyaltyAccountDto(0, points);

        ResponseEntity<LoyaltyAccountDto> response =
            client.postForEntity("/api/loyaltyAccounts", request, LoyaltyAccountDto.class);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        return response.getBody();
    }

    @BeforeEach
    public void setup() {
        Iterable<Customer> customers = customerRepository.findAll();
        for (Customer customer : customers) {
            customer.setLoyaltyAccount(null);
        }
        customerRepository.saveAll(customers);
        loyaltyAccountRepository.deleteAll();
    }

    @Test
    public void testCreateValidLoyaltyAccount() {

        LoyaltyAccountDto createdAccount = createLoyaltyAccount(VALID_POINTS);
        assertNotNull(createdAccount);
        assertEquals(VALID_POINTS, createdAccount.getPoints());
    }


    @Test
    public void testGetLoyaltyAccountByValidId() {

        LoyaltyAccountDto createdAccount = createLoyaltyAccount(VALID_POINTS);


        ResponseEntity<LoyaltyAccountDto> response =
                client.getForEntity("/api/loyaltyAccounts/" + createdAccount.getId(), LoyaltyAccountDto.class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        LoyaltyAccountDto account = response.getBody();
        assertNotNull(account);
        assertEquals(VALID_POINTS, account.getPoints());
    }


    @Test
    public void testGetAllLoyaltyAccounts() {

        LoyaltyAccountDto createdAccount = createLoyaltyAccount(VALID_POINTS);


        ResponseEntity<LoyaltyAccountDto[]> response =
                client.getForEntity("/api/loyaltyAccounts", LoyaltyAccountDto[].class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        LoyaltyAccountDto[] accounts = response.getBody();
        assertNotNull(accounts);
        assertTrue(accounts.length > 0);

        boolean foundCreated = false;
        for (LoyaltyAccountDto account : accounts) {
            if (account.getId() == createdAccount.getId()) {
                foundCreated = true;
                assertEquals(VALID_POINTS, account.getPoints());
            }
        }
        assertTrue(foundCreated);
    }


    @Test
    public void testUpdateLoyaltyAccountValid() {

        LoyaltyAccountDto createdAccount = createLoyaltyAccount(VALID_POINTS);


        LoyaltyAccountDto request = new LoyaltyAccountDto(0, 300);
        HttpEntity<LoyaltyAccountDto> entity = new HttpEntity<>(request);


        ResponseEntity<LoyaltyAccountDto> response = client.exchange(
        "/api/loyaltyAccounts/" + createdAccount.getId(),
                HttpMethod.PUT,
                entity,
                LoyaltyAccountDto.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        LoyaltyAccountDto updatedAccount = response.getBody();
        assertNotNull(updatedAccount);
        assertEquals(300, updatedAccount.getPoints());
    }


    @Test
    public void testDeleteLoyaltyAccountValid() {

        LoyaltyAccountDto createdAccount = createLoyaltyAccount(VALID_POINTS);


        ResponseEntity<Void> response = client.exchange(
            "/api/loyaltyAccounts/" + createdAccount.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }


    @Test
    public void testGetLoyaltyAccountByInvalidId() {


        ResponseEntity<String> response =
                client.getForEntity("/api/loyaltyAccounts/999", String.class);


        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}

