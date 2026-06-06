package com.example.demo.dto;

import java.util.List;

public record MembershipContext(Boolean subscriptionStatus, String effectiveTier, List<BenefitResult> benefits) {
}
