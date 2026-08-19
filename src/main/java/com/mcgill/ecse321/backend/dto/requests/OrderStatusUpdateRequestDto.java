package com.mcgill.ecse321.backend.dto.requests;

import jakarta.validation.constraints.NotNull;

public class OrderStatusUpdateRequestDto {

  // API-facing enum; JSON sends strings like "PENDING" or "PREPARED"
  public enum Status {
    PENDING,
    PREPARED,
    DELIVERED
  }

  @NotNull
  private Status status;

  public OrderStatusUpdateRequestDto() {
  }

  public OrderStatusUpdateRequestDto(Status status) {
    this.status = status;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }
}
