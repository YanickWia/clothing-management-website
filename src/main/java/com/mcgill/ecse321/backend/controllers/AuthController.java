package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.LoginRequestDto;
import com.mcgill.ecse321.backend.dto.response.AuthResponseDto;
import com.mcgill.ecse321.backend.model.Account;
import com.mcgill.ecse321.backend.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private AuthService authService;

  @PostMapping("/login")
  public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
    Account account = authService.login(request.getEmail(), request.getPassword());

    AuthResponseDto response = new AuthResponseDto(
        account.getId(),
        account.getEmail(),
        account.getName(),
        authService.getRole(account)
    );

    return ResponseEntity.ok(response);
  }

  @PostMapping("/logout")
  public ResponseEntity<Map<String, String>> logout() {
    return ResponseEntity.ok(Map.of("message", "Logout successful."));
  }
}