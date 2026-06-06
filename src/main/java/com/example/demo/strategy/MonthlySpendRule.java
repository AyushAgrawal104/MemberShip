package com.example.demo.strategy;

import org.springframework.stereotype.Component;

import com.example.demo.entity.RuleType;
import com.example.demo.entity.TierRuleConfig;

@Component
public class MonthlySpendRule extends AbstractComparableRule {
	@Override
	public RuleType supports() {
		return RuleType.MONTHLY_SPEND;
	}

	@Override
	public boolean evaluate(TierRuleConfig config, RuleEvaluationContext context) {
		return compare(context.monthlySpend(), config);
	}
}
