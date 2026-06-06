package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.YearMonth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class MonthlyUserStats {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long userId;
	@Column(name = "stats_month")
	private YearMonth month;
	private int orderCount;
	private BigDecimal totalSpend = BigDecimal.ZERO;

	@Version
	private Long version;

	public MonthlyUserStats(Long userId, YearMonth month) {
		this.userId = userId;
		this.month = month;
		this.totalSpend = BigDecimal.ZERO;
	}
}
