package com.mcgill.ecse321.backend.dto.requests;

import com.mcgill.ecse321.backend.model.Order;
import jakarta.validation.constraints.NotNull;

import java.sql.Date;

public class OrderRequestDto {
    @NotNull
    private Integer customerID;
    @NotNull
    private Date deliveryDate;
    private boolean useLoyaltyPoints = false;
    private Integer loyaltyPointsToRedeem;


    public OrderRequestDto(){
    }

    public OrderRequestDto(int customerId, Date dd, boolean useLoyaltyPoints, Integer loyaltyPointsToRedeem){
        this.deliveryDate = dd;
        this.customerID = customerId;
        this.useLoyaltyPoints = useLoyaltyPoints;
        this.loyaltyPointsToRedeem = loyaltyPointsToRedeem;
    }

    public OrderRequestDto(Order o) {
        this.customerID = o.getCustomer().getId();
        this.deliveryDate = o.getDeliveryDate();
        this.useLoyaltyPoints = false;
        this.loyaltyPointsToRedeem = null;
    }

    public Integer getCustomerID() {
        return customerID;
    }

    public void setCustomerID(int id) {
        this.customerID = id;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public boolean isUseLoyaltyPoints() {
        return useLoyaltyPoints;
    }
    public void setUseLoyaltyPoints(boolean useLoyaltyPoints) {
        this.useLoyaltyPoints = useLoyaltyPoints;
    }

    public Integer getLoyaltyPointsToRedeem() {
        return loyaltyPointsToRedeem;
    }

    public void setLoyaltyPointsToRedeem(Integer loyaltyPointsToRedeem) {
        this.loyaltyPointsToRedeem = loyaltyPointsToRedeem;
    }

}
