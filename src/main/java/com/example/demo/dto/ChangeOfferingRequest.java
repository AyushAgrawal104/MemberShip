package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeOfferingRequest(@NotNull Long offeringId) {
}
