package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;

@Entity
public class Address
{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;
  
  private String street;
  private String city;
  private String postalCode;
  private String country;

  //------------------------
  // CONSTRUCTORS
  //------------------------

  public Address() {}

  public Address(String aStreet, String aCity, String aPostalCode, String aCountry)
  {
    street = aStreet;
    city = aCity;
    postalCode = aPostalCode;
    country = aCountry;   
  }
 

  //------------------------
  // GETTERS AND SETTERS 
  //------------------------

  public String getStreet() {return street;}
  public void setStreet(String aStreet) {this.street = aStreet;}

  public String getCity() {return city;}
  public void setCity(String aCity) {this.city = aCity;}

  public String getPostalCode() {return postalCode;}
  public void setPostalCode(String aPostalCode) {this.postalCode = aPostalCode;}

  public String getCountry() {return country;}
  public void setCountry(String aCountry) {this.country = aCountry;}

  public int getId() { return id; }
  
}