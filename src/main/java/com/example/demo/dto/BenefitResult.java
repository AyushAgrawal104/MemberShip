package com.example.demo.dto;

import com.example.demo.entity.BenefitType;

public record BenefitResult(BenefitType type, String scopeType, String scopeId, String value, boolean applied) {
}
