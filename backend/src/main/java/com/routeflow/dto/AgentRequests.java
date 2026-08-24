package com.routeflow.dto;
import com.routeflow.enums.AvailabilityStatus; import jakarta.validation.constraints.NotNull;
public final class AgentRequests { private AgentRequests() {} public record Location(Double latitude, Double longitude, String zoneCode) {} public record Availability(@NotNull AvailabilityStatus status) {} }
