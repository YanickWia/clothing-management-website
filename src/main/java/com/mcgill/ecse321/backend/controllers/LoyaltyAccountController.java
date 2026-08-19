package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.LoyaltyAccountDto;
import com.mcgill.ecse321.backend.model.LoyaltyAccount;
import com.mcgill.ecse321.backend.services.LoyaltyAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/loyaltyAccounts")
public class LoyaltyAccountController {

    @Autowired
    private LoyaltyAccountService loyaltyAccountService;

    @PostMapping
    public ResponseEntity<LoyaltyAccountDto> createLoyaltyACcount(@RequestBody LoyaltyAccountDto request) {
        LoyaltyAccount loyaltyAccount = loyaltyAccountService.createLoyaltyAccount(
                request.getPoints()
        );
        return new ResponseEntity<>(convertToDto(loyaltyAccount), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoyaltyAccountDto> getLoyaltyAccount(@PathVariable int id) {
        LoyaltyAccount loyaltyAccount = loyaltyAccountService.getLoyaltyAccountById(id);
        return ResponseEntity.ok(convertToDto(loyaltyAccount));
    }

    @GetMapping
    public ResponseEntity<List<LoyaltyAccountDto>> getAllLoyaltyAccounts() {
        List<LoyaltyAccountDto> loyaltyAccounts = loyaltyAccountService.getAllLoyaltyAccounts()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(loyaltyAccounts);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoyaltyAccountDto>
    updateLoyaltyAccount(@PathVariable int id, @RequestBody LoyaltyAccountDto request) {
        LoyaltyAccount loyaltyAccount = loyaltyAccountService.updateLoyaltyAccount(
                id, request.getPoints()
        );
        return ResponseEntity.ok(convertToDto(loyaltyAccount));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoyaltyAccount(@PathVariable int id) {
        loyaltyAccountService.deleteLoyaltyAccount(id);
        return ResponseEntity.noContent().build();
    }


    private LoyaltyAccountDto convertToDto(LoyaltyAccount loyaltyAccount) {
        return new LoyaltyAccountDto(loyaltyAccount.getId(), loyaltyAccount.getPoints());
    }

}
