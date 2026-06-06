package com.example.demo.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.MonthlyUserStats;

public interface MonthlyUserStatsRepository extends JpaRepository<MonthlyUserStats, Long> {
	Optional<MonthlyUserStats> findByUserIdAndMonth(Long userId, YearMonth month);
	List<MonthlyUserStats> findByMonth(YearMonth month);
}
