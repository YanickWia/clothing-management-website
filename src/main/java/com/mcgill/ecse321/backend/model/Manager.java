package com.mcgill.ecse321.backend.model;/*PLEASE DO NOT EDIT THIS CODE*/

import jakarta.persistence.Entity;

@Entity
public class Manager extends Account {

  // 1. Mandatory JPA empty constructor
  public Manager() {
    super();
  }

  // 2. Developer constructor (Passes standard info up to the Account parent class)
  public Manager(String email, String password, String name) {
    super(email, password, name);
  }

}