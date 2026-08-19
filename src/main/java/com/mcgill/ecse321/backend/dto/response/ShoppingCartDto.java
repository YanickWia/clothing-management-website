package com.mcgill.ecse321.backend.dto.response;

import java.util.List;

public class ShoppingCartDto {
  private int id;
  private List<CartItemDto> cartItems;

  public ShoppingCartDto(int id, List<CartItemDto> cartItems) {
    this.id = id;
    this.cartItems = cartItems;
  }

  public int getId() {
    return id;
  }

  public List<CartItemDto> getCartItems() {
    return cartItems;
  }
}
