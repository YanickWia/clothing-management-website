package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import org.springframework.data.repository.CrudRepository;

public interface LoyaltyAccountRepository extends CrudRepository<LoyaltyAccount, Integer> {
}
