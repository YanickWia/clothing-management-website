package com.mcgill.ecse321.backend.model;

import jakarta.persistence.Entity;

@Entity
public class Employee extends Account {

  // 1. Mandatory JPA empty constructor
  public Employee() {
    super();
  }

  // 2. Developer constructor (Passes standard info up to the Account parent class)
  public Employee(String email, String password, String name) {
    super(email, password, name);
  }

}