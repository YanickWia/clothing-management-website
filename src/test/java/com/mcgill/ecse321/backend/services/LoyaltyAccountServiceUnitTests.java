package com.mcgill.ecse321.backend.services;


import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.LoyaltyAccountRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@SpringBootTest
@SuppressWarnings("null")
public class LoyaltyAccountServiceUnitTests {


    @Mock
    private LoyaltyAccountRepository loyaltyAccountRepository;

    @Mock
    private CustomerRepository customerRepository;


    @InjectMocks
    private LoyaltyAccountService loyaltyAccountService;


    /*
    Test that loyalty account cannot be created with negative points
    */
    @Test
    public void testCreateLoyaltyAccountNegativePointsThrows() {
        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
            loyaltyAccountService.createLoyaltyAccount(-8)
        );


        assertEquals("Points cannot be negative", ex.getMessage());
        verify(loyaltyAccountRepository, never()).save(any(LoyaltyAccount.class));
    }


    /*
    Trying to retrieve a loyalty account via nonexistent ID should throw ResourceNotFoundException
     */
    @Test
    public void testGetLoyaltyAccountByNonexistentIdThrows() {
        int id = 57;
        when(loyaltyAccountRepository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
            loyaltyAccountService.getLoyaltyAccountById(id)
        );

        assertEquals("Loyalty Account not found with id: 57", ex.getMessage());
    }


    /*
    Testing the creation of valid loyalty account with valid attributes
     */
    @Test
    public void testCreateValidLoyaltyAccount() {
        int points = 150;


        when(loyaltyAccountRepository.save(any(LoyaltyAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));


        LoyaltyAccount created = loyaltyAccountService.createLoyaltyAccount(points);


        assertNotNull(created);
        assertEquals(points, created.getPoints());
        verify(loyaltyAccountRepository, times(1)).save(any(LoyaltyAccount.class));
    }








    /*
    Testing the retrieval of loyalty accounts
     */
    @Test
    public void testGetAllLoyaltyAccounts() {
        LoyaltyAccount account1 = new LoyaltyAccount(150);
        LoyaltyAccount account2 = new LoyaltyAccount(300);
        LoyaltyAccount account3 = new LoyaltyAccount(650);


        when(loyaltyAccountRepository.findAll()).thenReturn(List.of(account1, account2, account3));


        List<LoyaltyAccount> accounts;
        accounts = loyaltyAccountService.getAllLoyaltyAccounts();


        assertNotNull(accounts);
        assertEquals(3, accounts.size());
        assertEquals(150, accounts.get(0).getPoints());
        assertEquals(300, accounts.get(1).getPoints());
        assertEquals(650, accounts.get(2).getPoints());
    }


    /*
    Tesing updating an accounts points with Valid ID and valid points
    Updates persist changes in repo and return updated account with new points value
     */
    @Test
    public void testUpdateLoyaltyAccountValid() {
        int id = 1;
        LoyaltyAccount existingAccount = new LoyaltyAccount(150);


        when(loyaltyAccountRepository.findById(id)).thenReturn(Optional.of(existingAccount));
        when(loyaltyAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        LoyaltyAccount updated = loyaltyAccountService.updateLoyaltyAccount(id, 300);


        assertNotNull(updated);
        assertEquals(300, updated.getPoints());
        verify(loyaltyAccountRepository, times(1)).save(any(LoyaltyAccount.class));
    }


    /*
    Testing the valid deletion of valid loyalty account
     */
    @Test
    public void testDeleteLoyaltyAccountValidId() {
        int id = 1;
        when(loyaltyAccountRepository.existsById(id)).thenReturn(true);
        when(customerRepository.findByLoyaltyAccount_Id(id)).thenReturn(List.of());


        loyaltyAccountService.deleteLoyaltyAccount(id);


        verify(loyaltyAccountRepository, times(1)).deleteById(id);
    }


    /*
    Attempting to delete loyalty account with invalid ID should throw exception
     */
    @Test
    public void testDeleteLoyaltyAccountInvalidIdThrows() {
        int id = 57;
        when(loyaltyAccountRepository.existsById(id)).thenReturn(false);
        when(customerRepository.findByLoyaltyAccount_Id(id)).thenReturn(List.of());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
            loyaltyAccountService.deleteLoyaltyAccount(id)
        );


        assertEquals("Loyalty Account not found with id: 57", ex.getMessage());
        verify(loyaltyAccountRepository, never()).deleteById(id);
    }
}
