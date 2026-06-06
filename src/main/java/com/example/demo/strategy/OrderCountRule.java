package com.example.demo.strategy;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.example.demo.entity.RuleType;
import com.example.demo.entity.TierRuleConfig;

@Component
public class OrderCountRule extends AbstractComparableRule {
	@Override
	public RuleType supports() {
		return RuleType.ORDER_COUNT;
	}

	@Override
	public boolean evaluate(TierRuleConfig config, RuleEvaluationContext context) {
		return compare(BigDecimal.valueOf(context.orderCount()), config);
	}
}
