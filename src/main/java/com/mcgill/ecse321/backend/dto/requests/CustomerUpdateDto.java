package com.mcgill.ecse321.backend.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerUpdateDto {

  @NotBlank( message = "Email cannot be blank")
  @Email( message = "Email is not valid")
  private String email;

  @NotBlank( message = "Password cannot be blank")
  @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
  private String password;

  @NotBlank( message = "Name cannot be blank")
  private String name;

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

}
