package com.example.demo.strategy;

import org.springframework.stereotype.Component;

import com.example.demo.entity.RuleType;
import com.example.demo.entity.TierRuleConfig;

@Component
public class CohortRule implements TierRuleStrategy {
	@Override
	public RuleType supports() {
		return RuleType.COHORT;
	}

	@Override
	public boolean evaluate(TierRuleConfig config, RuleEvaluationContext context) {
		if ("ALL".equalsIgnoreCase(config.getValue())) {
			return true;
		}
		return config.getValue().equalsIgnoreCase(context.cohort());
	}
}
