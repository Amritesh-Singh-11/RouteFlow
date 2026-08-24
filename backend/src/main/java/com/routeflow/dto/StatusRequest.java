package com.routeflow.dto;
import com.routeflow.enums.OrderStatus; import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull OrderStatus status, String remarks) {}
