package com.example.demo.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.BenefitType;
import com.example.demo.entity.DemoUser;
import com.example.demo.entity.MembershipOffering;
import com.example.demo.entity.MembershipPlan;
import com.example.demo.entity.MembershipTier;
import com.example.demo.entity.MonthlyUserStats;
import com.example.demo.entity.ProcessedEvent;
import com.example.demo.entity.RuleGroupOperator;
import com.example.demo.entity.RuleType;
import com.example.demo.entity.ScopeType;
import com.example.demo.entity.Subscription;
import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.entity.TierBenefit;
import com.example.demo.entity.TierRuleConfig;
import com.example.demo.entity.TierRuleGroup;
import com.example.demo.entity.UserTierState;
import com.example.demo.repository.DemoUserRepository;
import com.example.demo.repository.MembershipOfferingRepository;
import com.example.demo.repository.MembershipPlanRepository;
import com.example.demo.repository.MembershipTierRepository;
import com.example.demo.repository.MonthlyUserStatsRepository;
import com.example.demo.repository.ProcessedEventRepository;
import com.example.demo.repository.SubscriptionRepository;
import com.example.demo.repository.TierBenefitRepository;
import com.example.demo.repository.TierRuleConfigRepository;
import com.example.demo.repository.TierRuleGroupRepository;
import com.example.demo.repository.UserTierStateRepository;

@Component
public class DataSeeder implements CommandLineRunner {
	private final MembershipPlanRepository planRepository;
	private final MembershipTierRepository tierRepository;
	private final MembershipOfferingRepository offeringRepository;
	private final TierBenefitRepository benefitRepository;
	private final TierRuleConfigRepository ruleConfigRepository;
	private final TierRuleGroupRepository ruleGroupRepository;
	private final DemoUserRepository userRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final MonthlyUserStatsRepository statsRepository;
	private final UserTierStateRepository stateRepository;
	private final ProcessedEventRepository processedEventRepository;

	public DataSeeder(MembershipPlanRepository planRepository, MembershipTierRepository tierRepository,
			MembershipOfferingRepository offeringRepository, TierBenefitRepository benefitRepository,
			TierRuleConfigRepository ruleConfigRepository, TierRuleGroupRepository ruleGroupRepository,
			DemoUserRepository userRepository, SubscriptionRepository subscriptionRepository,
			MonthlyUserStatsRepository statsRepository, UserTierStateRepository stateRepository,
			ProcessedEventRepository processedEventRepository) {
		this.planRepository = planRepository;
		this.tierRepository = tierRepository;
		this.offeringRepository = offeringRepository;
		this.benefitRepository = benefitRepository;
		this.ruleConfigRepository = ruleConfigRepository;
		this.ruleGroupRepository = ruleGroupRepository;
		this.userRepository = userRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.statsRepository = statsRepository;
		this.stateRepository = stateRepository;
		this.processedEventRepository = processedEventRepository;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (planRepository.count() > 0) {
			return;
		}
		MembershipPlan monthly = planRepository.save(new MembershipPlan("MONTHLY", 30));
		MembershipPlan quarterly = planRepository.save(new MembershipPlan("QUARTERLY", 90));
		MembershipPlan yearly = planRepository.save(new MembershipPlan("YEARLY", 365));

		MembershipTier silver = tierRepository.save(new MembershipTier("SILVER", 1));
		MembershipTier gold = tierRepository.save(new MembershipTier("GOLD", 2));
		MembershipTier platinum = tierRepository.save(new MembershipTier("PLATINUM", 3));

		List<MembershipPlan> plans = List.of(monthly, quarterly, yearly);
		List<MembershipTier> tiers = List.of(silver, gold, platinum);
		for (MembershipPlan plan : plans) {
			for (MembershipTier tier : tiers) {
				BigDecimal price = BigDecimal.valueOf(plan.getDurationInDays()).multiply(BigDecimal.valueOf(tier.getRank() * 10L));
				offeringRepository.save(new MembershipOffering(plan.getId(), tier.getId(), price, true));
			}
		}

		seedBenefits(silver, gold, platinum);
		seedRules(gold, platinum);
		seedDemoData(silver, gold, platinum);
	}

	private void seedBenefits(MembershipTier silver, MembershipTier gold, MembershipTier platinum) {
		benefitRepository.save(new TierBenefit(silver.getId(), BenefitType.FREE_DELIVERY, null, null, "{\"enabled\":true}"));
		benefitRepository.save(new TierBenefit(silver.getId(), BenefitType.CATEGORY_DISCOUNT, ScopeType.CATEGORY,
				"ELECTRONICS", "{\"discountPercent\":5}"));

		benefitRepository.save(new TierBenefit(gold.getId(), BenefitType.FREE_DELIVERY, null, null, "{\"enabled\":true}"));
		benefitRepository.save(new TierBenefit(gold.getId(), BenefitType.CATEGORY_DISCOUNT, ScopeType.CATEGORY,
				"ELECTRONICS", "{\"discountPercent\":10}"));
		benefitRepository.save(new TierBenefit(gold.getId(), BenefitType.EARLY_ACCESS, null, null, "{\"enabled\":true}"));

		benefitRepository.save(new TierBenefit(platinum.getId(), BenefitType.FREE_DELIVERY, null, null, "{\"enabled\":true}"));
		benefitRepository.save(new TierBenefit(platinum.getId(), BenefitType.CATEGORY_DISCOUNT, ScopeType.CATEGORY,
				"ELECTRONICS", "{\"discountPercent\":15}"));
		benefitRepository.save(new TierBenefit(platinum.getId(), BenefitType.PRIORITY_SUPPORT, null, null,
				"{\"enabled\":true}"));
		benefitRepository.save(new TierBenefit(platinum.getId(), BenefitType.EXCLUSIVE_COUPON, null, null,
				"{\"code\":\"PLATINUM\"}"));
	}

	private void seedRules(MembershipTier gold, MembershipTier platinum) {
		ruleGroupRepository.save(new TierRuleGroup(gold.getId(), RuleGroupOperator.OR));
		ruleConfigRepository.save(new TierRuleConfig(gold.getId(), RuleType.ORDER_COUNT, ">=", "20"));
		ruleConfigRepository.save(new TierRuleConfig(gold.getId(), RuleType.MONTHLY_SPEND, ">=", "5000"));

		ruleGroupRepository.save(new TierRuleGroup(platinum.getId(), RuleGroupOperator.AND));
		ruleConfigRepository.save(new TierRuleConfig(platinum.getId(), RuleType.ORDER_COUNT, ">=", "50"));
		ruleConfigRepository.save(new TierRuleConfig(platinum.getId(), RuleType.MONTHLY_SPEND, ">=", "20000"));
	}

	private void seedDemoData(MembershipTier silver, MembershipTier gold, MembershipTier platinum) {
		userRepository.save(new DemoUser(101L, "Asha Silver", "asha.silver@example.com", "Pune"));
		userRepository.save(new DemoUser(102L, "Rohan Gold", "rohan.gold@example.com", "Delhi"));
		userRepository.save(new DemoUser(103L, "Mira Platinum", "mira.platinum@example.com", "Bengaluru"));
		userRepository.save(new DemoUser(104L, "Dev Cancelled", "dev.cancelled@example.com", "Mumbai"));
		userRepository.save(new DemoUser(105L, "Nisha Expired", "nisha.expired@example.com", "Jaipur"));

		MembershipOffering monthlySilver = offering("MONTHLY", "SILVER");
		MembershipOffering monthlyGold = offering("MONTHLY", "GOLD");
		MembershipOffering quarterlyGold = offering("QUARTERLY", "GOLD");
		MembershipOffering yearlySilver = offering("YEARLY", "SILVER");
		MembershipOffering yearlyPlatinum = offering("YEARLY", "PLATINUM");

		seedSubscription(101L, monthlySilver, silver, silver, silver, SubscriptionStatus.ACTIVE,
				LocalDate.now().minusDays(5), LocalDate.now().plusDays(25), 6, "1200");
		seedSubscription(102L, monthlyGold, gold, gold, gold, SubscriptionStatus.ACTIVE,
				LocalDate.now().minusDays(12), LocalDate.now().plusDays(18), 22, "5200");
		seedSubscription(103L, yearlyPlatinum, platinum, platinum, platinum, SubscriptionStatus.ACTIVE,
				LocalDate.now().minusDays(40), LocalDate.now().plusDays(325), 55, "25000");
		seedSubscription(104L, quarterlyGold, gold, silver, gold, SubscriptionStatus.CANCELLED,
				LocalDate.now().minusDays(45), LocalDate.now().plusDays(45), 4, "700");
		seedSubscription(105L, yearlySilver, silver, gold, gold, SubscriptionStatus.EXPIRED,
				LocalDate.now().minusDays(390), LocalDate.now().minusDays(25), 23, "6100");

		processedEventRepository.save(new ProcessedEvent("demo-order-102-001", Instant.now().minusSeconds(3600)));
	}

	private MembershipOffering offering(String planName, String tierName) {
		MembershipPlan plan = planRepository.findByName(planName).orElseThrow();
		MembershipTier tier = tierRepository.findByName(tierName).orElseThrow();
		return offeringRepository.findAll().stream()
				.filter(offering -> offering.getPlanId().equals(plan.getId()) && offering.getTierId().equals(tier.getId()))
				.findFirst()
				.orElseThrow();
	}

	private void seedSubscription(Long userId, MembershipOffering offering, MembershipTier purchasedTier,
			MembershipTier earnedTier, MembershipTier effectiveTier, SubscriptionStatus status, LocalDate startDate,
			LocalDate expiryDate, int orderCount, String totalSpend) {
		Subscription subscription = new Subscription();
		subscription.setUserId(userId);
		subscription.setOfferingId(offering.getId());
		subscription.setPurchasedTierId(purchasedTier.getId());
		subscription.setStartDate(startDate);
		subscription.setExpiryDate(expiryDate);
		subscription.setStatus(status);
		subscriptionRepository.save(subscription);

		MonthlyUserStats stats = new MonthlyUserStats(userId, YearMonth.now());
		stats.setOrderCount(orderCount);
		stats.setTotalSpend(new BigDecimal(totalSpend));
		statsRepository.save(stats);

		UserTierState state = new UserTierState(userId);
		state.setPurchasedTierId(purchasedTier.getId());
		state.setEarnedTierId(earnedTier.getId());
		state.setEffectiveTierId(effectiveTier.getId());
		state.setLastEvaluatedAt(Instant.now());
		stateRepository.save(state);
	}
}
