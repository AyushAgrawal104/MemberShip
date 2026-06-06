package com.example.demo.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCompletedEvent(String eventId, String orderId, Long userId, BigDecimal amount, Instant timestamp) {
}
