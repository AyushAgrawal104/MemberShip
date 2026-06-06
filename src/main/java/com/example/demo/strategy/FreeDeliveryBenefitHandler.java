package com.example.demo.strategy;

import org.springframework.stereotype.Component;

import com.example.demo.entity.BenefitType;

@Component
public class FreeDeliveryBenefitHandler extends AbstractBenefitHandler {
	@Override
	public BenefitType supports() {
		return BenefitType.FREE_DELIVERY;
	}
}
