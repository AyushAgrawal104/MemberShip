package com.example.demo.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.MonthlyUserStats;
import com.example.demo.entity.ProcessedEvent;
import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.event.OrderCompletedEvent;
import com.example.demo.repository.ProcessedEventRepository;
import com.example.demo.repository.SubscriptionRepository;

@Service
public class EventProcessingService {
	private final ProcessedEventRepository processedEventRepository;
	private final SubscriptionRepository subscriptionRepository;
	private final StatsService statsService;
	private final RuleEngineService ruleEngineService;
	private final EffectiveTierService effectiveTierService;

	public EventProcessingService(ProcessedEventRepository processedEventRepository,
			SubscriptionRepository subscriptionRepository, StatsService statsService, RuleEngineService ruleEngineService,
			EffectiveTierService effectiveTierService) {
		this.processedEventRepository = processedEventRepository;
		this.subscriptionRepository = subscriptionRepository;
		this.statsService = statsService;
		this.ruleEngineService = ruleEngineService;
		this.effectiveTierService = effectiveTierService;
	}

	@Transactional
	public void process(OrderCompletedEvent event) {
		if (processedEventRepository.existsById(event.eventId())) {
			return;
		}
		MonthlyUserStats stats = statsService.recordOrder(event.userId(), event.amount());
		subscriptionRepository.findTopByUserIdAndStatusOrderByStartDateDesc(event.userId(), SubscriptionStatus.ACTIVE)
				.ifPresent(subscription -> {
					Long earnedTierId = ruleEngineService.evaluateEarnedTier(event.userId(), stats.getOrderCount(),
							stats.getTotalSpend());
					effectiveTierService.applyTierFloor(event.userId(), subscription.getPurchasedTierId(), earnedTierId);
				});
		processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
	}
}
