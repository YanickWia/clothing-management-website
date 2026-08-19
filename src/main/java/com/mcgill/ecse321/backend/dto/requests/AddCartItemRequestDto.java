package com.mcgill.ecse321.backend.dto.requests;

public class AddCartItemRequestDto {
  private int productId;
  private int quantity;

  public AddCartItemRequestDto() {
  }

  public int getProductId() {
    return productId;
  }

  public void setProductId(int productId) {
    this.productId = productId;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }
}
