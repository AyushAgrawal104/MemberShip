package com.example.demo.strategy;

import com.example.demo.dto.BenefitResult;
import com.example.demo.entity.BenefitType;
import com.example.demo.entity.TierBenefit;

public interface BenefitHandler {
	BenefitType supports();
	BenefitResult apply(TierBenefit benefit);
}
