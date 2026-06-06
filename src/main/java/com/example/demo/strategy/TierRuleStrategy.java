package com.example.demo.strategy;

import com.example.demo.entity.RuleType;
import com.example.demo.entity.TierRuleConfig;

public interface TierRuleStrategy {
	RuleType supports();
	boolean evaluate(TierRuleConfig config, RuleEvaluationContext context);
}
