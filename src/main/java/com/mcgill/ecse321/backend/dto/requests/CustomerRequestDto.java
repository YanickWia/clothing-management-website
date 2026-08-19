package com.mcgill.ecse321.backend.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerRequestDto {
  @NotBlank( message = "Email cannot be blank")
  @Email( message = "Email is not valid")
  private String email;
  @NotBlank( message = "Password cannot be blank")
  @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
  private String password;
  @NotBlank( message = "Name cannot be blank")
  private String name;
  @NotBlank( message = "Street cannot be blank")
  private String street;
  @NotBlank( message = "City cannot be blank")
  private String city;
  @NotBlank( message = "Postal code cannot be blank")
  private String postalCode;
  @NotBlank( message = "Country cannot be blank")
  private String country;

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getStreet() { return street; }
  public void setStreet(String street) { this.street = street; }
  public String getCity() { return city; }
  public void setCity(String city) { this.city = city; }
  public String getPostalCode() { return postalCode; }
  public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
  public String getCountry() { return country; }
  public void setCountry(String country) { this.country = country; }
}