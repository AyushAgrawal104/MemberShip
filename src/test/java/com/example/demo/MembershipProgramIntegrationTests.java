package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import com.example.demo.dto.MembershipContext;
import com.example.demo.entity.MembershipOffering;
import com.example.demo.entity.MembershipTier;
import com.example.demo.entity.MonthlyUserStats;
import com.example.demo.entity.Subscription;
import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.entity.UserTierState;
import com.example.demo.event.OrderCompletedEvent;
import com.example.demo.repository.MembershipOfferingRepository;
import com.example.demo.repository.MembershipTierRepository;
import com.example.demo.repository.MonthlyUserStatsRepository;
import com.example.demo.repository.SubscriptionRepository;
import com.example.demo.repository.UserTierStateRepository;
import com.example.demo.scheduler.MembershipExpiryScheduler;
import com.example.demo.scheduler.TierRecalculationScheduler;
import com.example.demo.service.BenefitResolverService;
import com.example.demo.service.EffectiveTierService;
import com.example.demo.service.EventProcessingService;
import com.example.demo.service.MembershipContextService;
import com.example.demo.service.RuleEngineService;
import com.example.demo.service.StatsService;
import com.example.demo.service.SubscriptionService;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class MembershipProgramIntegrationTests {
	private final SubscriptionService subscriptionService;
	private final RuleEngineService ruleEngineService;
	private final BenefitResolverService benefitResolverService;
	private final EffectiveTierService effectiveTierService;
	private final MembershipContextService contextService;
	private final EventProcessingService eventProcessingService;
	private final StatsService statsService;
	private final MembershipExpiryScheduler expiryScheduler;
	private final TierRecalculationScheduler recalculationScheduler;
	private final MembershipOfferingRepository offeringRepository;
	private final MembershipTierRepository tierRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final UserTierStateRepository stateRepository;
	private final MonthlyUserStatsRepository statsRepository;

	@Autowired
	MembershipProgramIntegrationTests(SubscriptionService subscriptionService, RuleEngineService ruleEngineService,
			BenefitResolverService benefitResolverService, EffectiveTierService effectiveTierService,
			MembershipContextService contextService, EventProcessingService eventProcessingService, StatsService statsService,
			MembershipExpiryScheduler expiryScheduler, TierRecalculationScheduler recalculationScheduler,
			MembershipOfferingRepository offeringRepository, MembershipTierRepository tierRepository,
			SubscriptionRepository subscriptionRepository, UserTierStateRepository stateRepository,
			MonthlyUserStatsRepository statsRepository) {
		this.subscriptionService = subscriptionService;
		this.ruleEngineService = ruleEngineService;
		this.benefitResolverService = benefitResolverService;
		this.effectiveTierService = effectiveTierService;
		this.contextService = contextService;
		this.eventProcessingService = eventProcessingService;
		this.statsService = statsService;
		this.expiryScheduler = expiryScheduler;
		this.recalculationScheduler = recalculationScheduler;
		this.offeringRepository = offeringRepository;
		this.tierRepository = tierRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.stateRepository = stateRepository;
		this.statsRepository = statsRepository;
	}

	@Test
	void subscriptionLifecycleAndMembershipContextWork() {
		Long userId = 1001L;
		Subscription subscription = subscriptionService.subscribe(userId, offering("SILVER").getId());

		assertThat(subscription.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
		assertThat(contextService.contextFor(userId).effectiveTier()).isEqualTo("SILVER");

		Subscription upgraded = subscriptionService.upgrade(subscription.getId(), offering("GOLD").getId());
		assertThat(upgraded.getPurchasedTierId()).isEqualTo(tier("GOLD").getId());

		subscriptionService.cancel(subscription.getId());
		assertThat(subscriptionRepository.findById(subscription.getId()).orElseThrow().getStatus())
				.isEqualTo(SubscriptionStatus.CANCELLED);
	}

	@Test
	void ruleEngineSupportsGoldOrAndPlatinumAndCompositions() {
		assertThat(tierName(ruleEngineService.evaluateEarnedTier(1002L, 20, BigDecimal.ZERO))).isEqualTo("GOLD");
		assertThat(tierName(ruleEngineService.evaluateEarnedTier(1003L, 1, BigDecimal.valueOf(5000)))).isEqualTo("GOLD");
		assertThat(tierName(ruleEngineService.evaluateEarnedTier(1004L, 50, BigDecimal.valueOf(20000)))).isEqualTo("PLATINUM");
		assertThat(tierName(ruleEngineService.evaluateEarnedTier(1005L, 50, BigDecimal.valueOf(100)))).isEqualTo("GOLD");
	}

	@Test
	void benefitResolverReturnsSeededTierBenefits() {
		assertThat(benefitResolverService.resolveBenefits(tier("PLATINUM").getId()))
				.extracting(result -> result.type().name())
				.containsExactlyInAnyOrder("FREE_DELIVERY", "CATEGORY_DISCOUNT", "PRIORITY_SUPPORT", "EXCLUSIVE_COUPON");
	}

	@Test
	void effectiveTierNeverFallsBelowPurchasedTier() {
		Long userId = 1006L;
		UserTierState state = effectiveTierService.applyTierFloor(userId, tier("GOLD").getId(), tier("SILVER").getId());
		assertThat(tierName(state.getEffectiveTierId())).isEqualTo("GOLD");
	}

	@Test
	void eventProcessingUpdatesStatsRecalculatesTierAndIsIdempotent() {
		Long userId = 1007L;
		subscriptionService.subscribe(userId, offering("SILVER").getId());
		OrderCompletedEvent event = new OrderCompletedEvent("event-1007", "order-1007", userId,
				BigDecimal.valueOf(5000), Instant.now());

		eventProcessingService.process(event);
		eventProcessingService.process(event);

		MonthlyUserStats stats = statsService.currentStats(userId);
		assertThat(stats.getOrderCount()).isEqualTo(1);
		assertThat(stats.getTotalSpend()).isEqualByComparingTo("5000");
		assertThat(tierName(stateRepository.findById(userId).orElseThrow().getEffectiveTierId())).isEqualTo("GOLD");
	}

	@Test
	void schedulersExpireMembershipsAndRecalculateTiers() {
		Long userId = 1008L;
		Subscription subscription = subscriptionService.subscribe(userId, offering("SILVER").getId());
		subscription.setExpiryDate(LocalDate.now().minusDays(1));
		subscriptionRepository.save(subscription);

		expiryScheduler.expireMemberships();
		assertThat(subscriptionRepository.findById(subscription.getId()).orElseThrow().getStatus())
				.isEqualTo(SubscriptionStatus.EXPIRED);

		Long activeUserId = 1009L;
		subscriptionService.subscribe(activeUserId, offering("SILVER").getId());
		statsRepository.save(statsService.recordOrder(activeUserId, BigDecimal.valueOf(5000)));
		recalculationScheduler.recalculateTiers();

		assertThat(tierName(stateRepository.findById(activeUserId).orElseThrow().getEffectiveTierId())).isEqualTo("GOLD");
	}

	@Test
	void checkoutContextContainsStatusEffectiveTierAndBenefits() {
		Long userId = 1010L;
		subscriptionService.subscribe(userId, offering("SILVER").getId());

		MembershipContext context = contextService.contextFor(userId);

		assertThat(context.subscriptionStatus()).isEqualTo("ACTIVE");
		assertThat(context.effectiveTier()).isEqualTo("SILVER");
		assertThat(context.benefits()).hasSize(2);
	}

	private MembershipOffering offering(String tierName) {
		Long tierId = tier(tierName).getId();
		return offeringRepository.findByActiveTrue().stream()
				.filter(offering -> offering.getTierId().equals(tierId))
				.findFirst()
				.orElseThrow();
	}

	private MembershipTier tier(String name) {
		return tierRepository.findByName(name).orElseThrow();
	}

	private String tierName(Long tierId) {
		return tierRepository.findById(tierId).orElseThrow().getName();
	}
}
