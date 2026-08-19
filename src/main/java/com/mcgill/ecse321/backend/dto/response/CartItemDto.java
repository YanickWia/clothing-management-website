package com.mcgill.ecse321.backend.dto.response;

public class CartItemDto {
  private int id;
  private int quantity;
  private int productId;
  private String productName;
  private double price;

  //Adding details to cartitem
  private String description;
  private String color;
  private String size;
  private int availableQuantity;

  public CartItemDto(int id, int quantity, int productId, String productName, double price,
                     String description, String color, String size, int availableQuantity) {
    this.id = id;
    this.quantity = quantity;
    this.productId = productId;
    this.productName = productName;
    this.price = price;

    //Add item details yw
    this.description = description;
    this.color = color;
    this.size = size;
    this.availableQuantity = availableQuantity;

  }

  public int getId() {
    return id;
  }

  public int getQuantity() {
    return quantity;
  }

  public int getProductId() {
    return productId;
  }

  public String getProductName() {
    return productName;
  }

  public double getPrice() {
    return price;
  }

  public String getDescription() {
    return description;
  }

    public String getColor() {
        return color;
    }

    public String getSize() {
        return size;
    }

    public int getAvailableQuantity() {
      return availableQuantity;
    }

}
