package com.example.demo.factory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.demo.entity.RuleType;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.strategy.TierRuleStrategy;

@Component
public class TierRuleFactory {
	private final Map<RuleType, TierRuleStrategy> strategies = new EnumMap<>(RuleType.class);

	public TierRuleFactory(List<TierRuleStrategy> strategies) {
		strategies.forEach(strategy -> this.strategies.put(strategy.supports(), strategy));
	}

	public TierRuleStrategy get(RuleType type) {
		TierRuleStrategy strategy = strategies.get(type);
		if (strategy == null) {
			throw new BusinessRuleException("No tier rule strategy found for " + type);
		}
		return strategy;
	}
}
