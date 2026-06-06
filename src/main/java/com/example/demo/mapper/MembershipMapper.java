package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.BenefitResult;
import com.example.demo.entity.TierBenefit;

@Component
public class MembershipMapper {
	public BenefitResult toBenefitResult(TierBenefit benefit) {
		String scopeType = benefit.getScopeType() == null ? null : benefit.getScopeType().name();
		return new BenefitResult(benefit.getBenefitType(), scopeType, benefit.getScopeId(), benefit.getConfigJson(), true);
	}
}
