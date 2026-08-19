package com.mcgill.ecse321.backend.dto.response;

public class CustomerDto extends AccountDto {
  private AddressDto address;
  private Integer loyaltyPoints;

  public CustomerDto(){
    super();
  }

  public CustomerDto(int id, String email, String name, AddressDto address, Integer loyaltyPoints){
    super(id, email, name);
    this.address = address;
    this.loyaltyPoints = loyaltyPoints;
  }

  public AddressDto getAddress(){
    return address;
  }
  public void setAddress(AddressDto address){
    this.address = address;
  }

  public Integer getLoyaltyPoints(){
    return loyaltyPoints;
  }
  public void setLoyaltyPoints(Integer loyaltyPoints){
    this.loyaltyPoints = loyaltyPoints;
  }

}
