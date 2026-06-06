package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record SubscribeRequest(@NotNull Long userId, @NotNull Long offeringId) {
}
