package com.mcgill.ecse321.backend.services;

import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.LoyaltyAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class LoyaltyAccountService {

    @Autowired
    private LoyaltyAccountRepository loyaltyAccountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public LoyaltyAccount createLoyaltyAccount(int points) {
        if (points < 0) {
            throw new BusinessRuleViolationException("Points cannot be negative");
        }
        LoyaltyAccount loyaltyAccount = new LoyaltyAccount(points);

        loyaltyAccountRepository.save(Objects.requireNonNull(loyaltyAccount));
        return loyaltyAccount;
    }

    @Transactional
    public LoyaltyAccount getLoyaltyAccountById(int id) {
        return loyaltyAccountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Loyalty Account not found with id: " + id));
    }

    @Transactional
    public List<LoyaltyAccount> getAllLoyaltyAccounts() {
        return (List<LoyaltyAccount>) loyaltyAccountRepository.findAll();
    }

    @Transactional
    public LoyaltyAccount updateLoyaltyAccount(int id, int points) {
        LoyaltyAccount loyaltyAccount = loyaltyAccountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Loyalty Account not found with id: " + id));

        if (points > 0) {loyaltyAccount.setPoints(points);}

        loyaltyAccountRepository.save(Objects.requireNonNull(loyaltyAccount));
        return loyaltyAccount;
    }

    @Transactional
    public void deleteLoyaltyAccount(int id) {
        if (!loyaltyAccountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Loyalty Account not found with id: " + id);
        }
        List<Customer> customers = customerRepository.findByLoyaltyAccount_Id(id);
        for (Customer customer : customers) {
            customer.setLoyaltyAccount(null);
        }
        customerRepository.saveAll(customers);
        loyaltyAccountRepository.deleteById(id);
    }

}
