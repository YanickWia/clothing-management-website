package com.mcgill.ecse321.backend.model.converters;

import com.mcgill.ecse321.backend.model.Order;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConverter implements AttributeConverter<Order.OrderStatus, String> {

  @Override
  public String convertToDatabaseColumn(Order.OrderStatus attribute) {
    return attribute == null ? null : attribute.name();
  }

  @Override
  public Order.OrderStatus convertToEntityAttribute(String dbData) {
    if (dbData == null || dbData.trim().isEmpty()) {
      return Order.OrderStatus.Pending;
    }

    String normalized = dbData.trim();

    if (normalized.equalsIgnoreCase("Pending")) {
      return Order.OrderStatus.Pending;
    }
    if (normalized.equalsIgnoreCase("Prepared")) {
      return Order.OrderStatus.Prepared;
    }
    if (normalized.equalsIgnoreCase("Delivered")) {
      return Order.OrderStatus.Delivered;
    }
    if (normalized.equalsIgnoreCase("Cancelled")) {
      return Order.OrderStatus.Cancelled;
    }

    // Legacy values from previous enum versions
    if (normalized.equalsIgnoreCase("Processing") || normalized.equalsIgnoreCase("Shipped")) {
      return Order.OrderStatus.Prepared;
    }
    if (normalized.equalsIgnoreCase("Returned")) {
      return Order.OrderStatus.Cancelled;
    }

    // Fallback to pending to keep the system functional with unknown values.
    return Order.OrderStatus.Pending;
  }
}
