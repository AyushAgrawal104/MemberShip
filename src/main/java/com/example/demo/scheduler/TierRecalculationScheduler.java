package com.example.demo.scheduler;

import java.time.YearMonth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.repository.MonthlyUserStatsRepository;
import com.example.demo.repository.SubscriptionRepository;
import com.example.demo.service.EffectiveTierService;
import com.example.demo.service.RuleEngineService;

@Component
public class TierRecalculationScheduler {
	private final MonthlyUserStatsRepository statsRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final RuleEngineService ruleEngineService;
	private final EffectiveTierService effectiveTierService;

	public TierRecalculationScheduler(MonthlyUserStatsRepository statsRepository, SubscriptionRepository subscriptionRepository,
			RuleEngineService ruleEngineService, EffectiveTierService effectiveTierService) {
		this.statsRepository = statsRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.ruleEngineService = ruleEngineService;
		this.effectiveTierService = effectiveTierService;
	}

	@Transactional
	@Scheduled(fixedDelayString = "PT6H")
	public void recalculateTiers() {
		statsRepository.findByMonth(YearMonth.now()).forEach(stats -> subscriptionRepository
				.findTopByUserIdAndStatusOrderByStartDateDesc(stats.getUserId(), SubscriptionStatus.ACTIVE)
				.ifPresent(subscription -> {
					Long earnedTierId = ruleEngineService.evaluateEarnedTier(stats.getUserId(), stats.getOrderCount(),
							stats.getTotalSpend());
					effectiveTierService.applyTierFloor(stats.getUserId(), subscription.getPurchasedTierId(), earnedTierId);
				}));
	}
}
