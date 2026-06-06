package com.example.demo.strategy;

import org.springframework.stereotype.Component;

import com.example.demo.entity.BenefitType;

@Component
public class CategoryDiscountBenefitHandler extends AbstractBenefitHandler {
	@Override
	public BenefitType supports() {
		return BenefitType.CATEGORY_DISCOUNT;
	}
}
