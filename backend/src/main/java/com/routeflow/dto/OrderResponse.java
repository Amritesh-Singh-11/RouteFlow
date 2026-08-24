package com.routeflow.dto;
import com.routeflow.enums.*; import java.math.BigDecimal; import java.time.Instant;
public record OrderResponse(Long id,String orderNumber,OrderStatus status,OrderType orderType,PaymentType paymentType,double actualWeight,double volumetricWeight,double billableWeight,BigDecimal deliveryCharge,BigDecimal codSurcharge,BigDecimal totalCharge,String customerName,String pickupCity,String dropCity,String pickupZone,String dropZone,String assignedAgent,Instant createdAt,Instant updatedAt) {}
