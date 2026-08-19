package com.mcgill.ecse321.backend.repository;

import com.mcgill.ecse321.backend.model.Address;
import org.springframework.data.repository.CrudRepository;

public interface AddressRepository extends CrudRepository<Address, Integer> {

}
