package com.example.demo.strategy;

import com.example.demo.dto.BenefitResult;
import com.example.demo.entity.TierBenefit;

abstract class AbstractBenefitHandler implements BenefitHandler {
	@Override
	public BenefitResult apply(TierBenefit benefit) {
		String scope = benefit.getScopeType() == null ? null : benefit.getScopeType().name();
		return new BenefitResult(benefit.getBenefitType(), scope, benefit.getScopeId(), benefit.getConfigJson(), true);
	}
}
