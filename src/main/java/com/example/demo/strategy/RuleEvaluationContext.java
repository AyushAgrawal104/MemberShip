package com.example.demo.strategy;

import java.math.BigDecimal;

public record RuleEvaluationContext(Long userId, int orderCount, BigDecimal monthlySpend, String cohort) {
}
