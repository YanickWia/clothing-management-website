package com.mcgill.ecse321.backend.model;

import jakarta.persistence.*;

@Entity
public class LoyaltyAccount
{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;


  private int points;

  //------------------------
  // ASSOCIATIONS
  //------------------------



  //------------------------
  // CONSTRUCTORS
  //------------------------

  public LoyaltyAccount() {}

  public LoyaltyAccount(int aPoints)
  {
    points = aPoints;
  }


  //------------------------
  // GETTERS AND SETTERS
  //------------------------
  public int getId() {return id;}

  public int getPoints() {return points;}
  public void setPoints(int aPoints) {this.points = aPoints;}

}

  