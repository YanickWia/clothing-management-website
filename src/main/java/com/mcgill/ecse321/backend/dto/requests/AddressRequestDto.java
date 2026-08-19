package com.mcgill.ecse321.backend.dto.requests;

import jakarta.validation.constraints.NotBlank;

public class AddressRequestDto {

  @NotBlank( message = "Street cannot be blank")
  private String street;
  @NotBlank( message = "City cannot be blank")
  private String city;
  @NotBlank( message = "Postal code cannot be blank")
  private String postalCode;
  @NotBlank( message = "Country cannot be blank")
  private String country;

  public AddressRequestDto(String street, String city, String postalCode, String country) {
    this.street = street;
    this.city = city;
    this.postalCode = postalCode;
    this.country = country;
  }

  public AddressRequestDto(){
  }

  public String getStreet() { return street; }
  public void setStreet(String street) { this.street = street; }

  public String getCity() { return city; }
  public void setCity(String city) { this.city = city; }

  public String getPostalCode() { return postalCode; }
  public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

  public String getCountry() { return country; }
  public void setCountry(String country) { this.country = country; }
}