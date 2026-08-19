package com.mcgill.ecse321.backend.dto;

public class LoyaltyAccountDto {
    private int points;
    private int id;

    public LoyaltyAccountDto(int id, int points) {
        this.points = points;
        this.id = id;
    }

    public int getPoints() {return points; }
    public void setPoints(int new_points) {this.points = new_points;}

    public int getId() {return id; }

}
