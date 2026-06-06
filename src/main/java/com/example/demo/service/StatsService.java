package com.example.demo.service;

import java.math.BigDecimal;
import java.time.YearMonth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.MonthlyUserStats;
import com.example.demo.repository.MonthlyUserStatsRepository;

@Service
public class StatsService {
	private final MonthlyUserStatsRepository statsRepository;

	public StatsService(MonthlyUserStatsRepository statsRepository) {
		this.statsRepository = statsRepository;
	}

	@Transactional
	public MonthlyUserStats recordOrder(Long userId, BigDecimal amount) {
		MonthlyUserStats stats = statsRepository.findByUserIdAndMonth(userId, YearMonth.now())
				.orElseGet(() -> new MonthlyUserStats(userId, YearMonth.now()));
		stats.setOrderCount(stats.getOrderCount() + 1);
		stats.setTotalSpend(stats.getTotalSpend().add(amount));
		return statsRepository.save(stats);
	}

	public MonthlyUserStats currentStats(Long userId) {
		return statsRepository.findByUserIdAndMonth(userId, YearMonth.now())
				.orElseGet(() -> new MonthlyUserStats(userId, YearMonth.now()));
	}
}
