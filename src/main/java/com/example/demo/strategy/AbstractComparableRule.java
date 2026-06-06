package com.example.demo.strategy;

import java.math.BigDecimal;

import com.example.demo.entity.TierRuleConfig;

abstract class AbstractComparableRule implements TierRuleStrategy {
	boolean compare(BigDecimal actual, TierRuleConfig config) {
		BigDecimal expected = new BigDecimal(config.getValue());
		int result = actual.compareTo(expected);
		return switch (config.getOperator()) {
			case ">=" -> result >= 0;
			case ">" -> result > 0;
			case "<=" -> result <= 0;
			case "<" -> result < 0;
			case "==" -> result == 0;
			default -> false;
		};
	}
}
