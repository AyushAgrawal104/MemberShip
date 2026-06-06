package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.MembershipOffering;
import com.example.demo.entity.MembershipPlan;
import com.example.demo.entity.MonthlyUserStats;
import com.example.demo.entity.Subscription;
import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MembershipOfferingRepository;
import com.example.demo.repository.MembershipPlanRepository;
import com.example.demo.repository.SubscriptionRepository;

@Service
public class SubscriptionService {
	private final SubscriptionRepository subscriptionRepository;
	private final MembershipOfferingRepository offeringRepository;
	private final MembershipPlanRepository planRepository;
	private final StatsService statsService;
	private final RuleEngineService ruleEngineService;
	private final EffectiveTierService effectiveTierService;

	public SubscriptionService(SubscriptionRepository subscriptionRepository,
			MembershipOfferingRepository offeringRepository, MembershipPlanRepository planRepository, StatsService statsService,
			RuleEngineService ruleEngineService, EffectiveTierService effectiveTierService) {
		this.subscriptionRepository = subscriptionRepository;
		this.offeringRepository = offeringRepository;
		this.planRepository = planRepository;
		this.statsService = statsService;
		this.ruleEngineService = ruleEngineService;
		this.effectiveTierService = effectiveTierService;
	}

	@Transactional
	public Subscription subscribe(Long userId, Long offeringId) {
		subscriptionRepository.findTopByUserIdAndStatusOrderByStartDateDesc(userId, SubscriptionStatus.ACTIVE)
				.ifPresent(existing -> {
					throw new BusinessRuleException("User already has an active subscription");
				});
		Subscription subscription = createSubscription(userId, offeringId);
		Subscription saved = subscriptionRepository.save(subscription);
		refreshTierState(userId, saved.getPurchasedTierId());
		return saved;
	}

	@Transactional
	public Subscription upgrade(Long subscriptionId, Long offeringId) {
		Subscription subscription = activeSubscription(subscriptionId);
		MembershipOffering offering = activeOffering(offeringId);
		if (offering.getTierId().equals(subscription.getPurchasedTierId())) {
			throw new BusinessRuleException("Requested offering is already the purchased tier");
		}
		subscription.setOfferingId(offering.getId());
		subscription.setPurchasedTierId(offering.getTierId());
		refreshTierState(subscription.getUserId(), offering.getTierId());
		return subscriptionRepository.save(subscription);
	}

	@Transactional
	public Subscription downgrade(Long subscriptionId, Long offeringId) {
		return upgrade(subscriptionId, offeringId);
	}

	@Transactional
	public void cancel(Long subscriptionId) {
		Subscription subscription = activeSubscription(subscriptionId);
		subscription.setStatus(SubscriptionStatus.CANCELLED);
		subscriptionRepository.save(subscription);
		refreshTierState(subscription.getUserId(), subscription.getPurchasedTierId());
	}

	public List<Subscription> userSubscriptions(Long userId) {
		return subscriptionRepository.findByUserIdOrderByStartDateDesc(userId);
	}

	public Subscription activeForUser(Long userId) {
		return subscriptionRepository.findTopByUserIdAndStatusOrderByStartDateDesc(userId, SubscriptionStatus.ACTIVE)
				.orElseThrow(() -> new ResourceNotFoundException("No active subscription found for user " + userId));
	}

	private Subscription createSubscription(Long userId, Long offeringId) {
		MembershipOffering offering = activeOffering(offeringId);
		MembershipPlan plan = planRepository.findById(offering.getPlanId())
				.orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + offering.getPlanId()));
		Subscription subscription = new Subscription();
		subscription.setUserId(userId);
		subscription.setOfferingId(offering.getId());
		subscription.setPurchasedTierId(offering.getTierId());
		subscription.setStartDate(LocalDate.now());
		subscription.setExpiryDate(LocalDate.now().plusDays(plan.getDurationInDays()));
		subscription.setStatus(SubscriptionStatus.ACTIVE);
		return subscription;
	}

	private Subscription activeSubscription(Long id) {
		Subscription subscription = subscriptionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + id));
		if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
			throw new BusinessRuleException("Subscription is not active");
		}
		return subscription;
	}

	private MembershipOffering activeOffering(Long offeringId) {
		MembershipOffering offering = offeringRepository.findById(offeringId)
				.orElseThrow(() -> new ResourceNotFoundException("Offering not found: " + offeringId));
		if (!offering.isActive()) {
			throw new BusinessRuleException("Offering is inactive");
		}
		return offering;
	}

	private void refreshTierState(Long userId, Long purchasedTierId) {
		MonthlyUserStats stats = statsService.currentStats(userId);
		Long earnedTierId = ruleEngineService.evaluateEarnedTier(userId, stats.getOrderCount(), stats.getTotalSpend());
		effectiveTierService.applyTierFloor(userId, purchasedTierId, earnedTierId);
	}
}
