package com.example.demo.strategy;

import org.springframework.stereotype.Component;

import com.example.demo.entity.BenefitType;

@Component
public class PrioritySupportBenefitHandler extends AbstractBenefitHandler {
	@Override
	public BenefitType supports() {
		return BenefitType.PRIORITY_SUPPORT;
	}
}
