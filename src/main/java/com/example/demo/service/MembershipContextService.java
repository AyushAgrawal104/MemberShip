package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.MembershipContext;
import com.example.demo.entity.MembershipTier;
import com.example.demo.entity.Subscription;

@Service
public class MembershipContextService {
	private final SubscriptionService subscriptionService;
	private final EffectiveTierService effectiveTierService;
	private final BenefitResolverService benefitResolverService;

	public MembershipContextService(SubscriptionService subscriptionService, EffectiveTierService effectiveTierService,
			BenefitResolverService benefitResolverService) {
		this.subscriptionService = subscriptionService;
		this.effectiveTierService = effectiveTierService;
		this.benefitResolverService = benefitResolverService;
	}

	public MembershipContext contextFor(Long userId) {
		Subscription subscription = subscriptionService.activeForUser(userId);
		MembershipTier tier = effectiveTierService.effectiveTier(userId);
		return new MembershipContext(subscription.getStatus().name(), tier.getName(),
				benefitResolverService.resolveBenefits(tier.getId()));
	}
}
