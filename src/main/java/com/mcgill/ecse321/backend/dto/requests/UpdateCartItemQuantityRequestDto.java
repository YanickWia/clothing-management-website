package com.mcgill.ecse321.backend.dto.requests;

public class UpdateCartItemQuantityRequestDto {
  private int quantity;

  public UpdateCartItemQuantityRequestDto() {
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }
}
