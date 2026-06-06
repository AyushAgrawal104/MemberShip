package com.example.demo.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.MembershipTier;
import com.example.demo.entity.RuleGroupOperator;
import com.example.demo.entity.TierRuleConfig;
import com.example.demo.factory.TierRuleFactory;
import com.example.demo.repository.MembershipTierRepository;
import com.example.demo.repository.TierRuleConfigRepository;
import com.example.demo.repository.TierRuleGroupRepository;
import com.example.demo.strategy.RuleEvaluationContext;

@Service
public class RuleEngineService {
	private final MembershipTierRepository tierRepository;
	private final TierRuleConfigRepository configRepository;
	private final TierRuleGroupRepository groupRepository;
	private final TierRuleFactory ruleFactory;

	public RuleEngineService(MembershipTierRepository tierRepository, TierRuleConfigRepository configRepository,
			TierRuleGroupRepository groupRepository, TierRuleFactory ruleFactory) {
		this.tierRepository = tierRepository;
		this.configRepository = configRepository;
		this.groupRepository = groupRepository;
		this.ruleFactory = ruleFactory;
	}

	public Long evaluateEarnedTier(Long userId, int orderCount, BigDecimal monthlySpend) {
		RuleEvaluationContext context = new RuleEvaluationContext(userId, orderCount, monthlySpend, "DEFAULT");
		return tierRepository.findAll().stream()
				.sorted(Comparator.comparingInt((MembershipTier tier) -> tier.getRank()).reversed())
				.filter(tier -> evaluateTier(tier.getId(), context))
				.findFirst()
				.or(() -> tierRepository.findByRank(1))
				.map(MembershipTier::getId)
				.orElse(null);
	}

	public boolean evaluateTier(Long tierId, RuleEvaluationContext context) {
		List<TierRuleConfig> configs = configRepository.findByTierId(tierId);
		if (configs.isEmpty()) {
			return true;
		}
		RuleGroupOperator operator = groupRepository.findByTierId(tierId)
				.map(group -> group.getOperator())
				.orElse(RuleGroupOperator.AND);
		return operator == RuleGroupOperator.AND
				? configs.stream().allMatch(config -> ruleFactory.get(config.getRuleType()).evaluate(config, context))
				: configs.stream().anyMatch(config -> ruleFactory.get(config.getRuleType()).evaluate(config, context));
	}
}
