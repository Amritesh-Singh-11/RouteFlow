package com.routeflow.dto;

import com.routeflow.enums.OrderStatus;
import java.time.*;
import java.util.List;

public record TrackingResponse(OrderResponse order, List<HistoryEvent> history, List<Attempt> attempts) {
    public record HistoryEvent(Long id, OrderStatus status, String actorName, Instant timestamp, String remarks) {}
    public record Attempt(Integer attemptNumber, LocalDate scheduledDate, String status, String failureReason, Instant createdAt, Instant completedAt) {}
}
