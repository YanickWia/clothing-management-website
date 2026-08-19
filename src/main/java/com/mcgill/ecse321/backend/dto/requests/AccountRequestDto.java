package com.mcgill.ecse321.backend.dto.requests;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AccountRequestDto {
  @NotBlank
  @Email
  private String email;

  @Size(min = 6, max = 20)
  private String password;

  @NotBlank(message = "Name is required.")
  private String name;

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
}