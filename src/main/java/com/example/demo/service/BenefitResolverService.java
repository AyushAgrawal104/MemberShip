package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.BenefitResult;
import com.example.demo.factory.BenefitHandlerFactory;
import com.example.demo.repository.TierBenefitRepository;

@Service
public class BenefitResolverService {
	private final TierBenefitRepository benefitRepository;
	private final BenefitHandlerFactory handlerFactory;

	public BenefitResolverService(TierBenefitRepository benefitRepository, BenefitHandlerFactory handlerFactory) {
		this.benefitRepository = benefitRepository;
		this.handlerFactory = handlerFactory;
	}

	public List<BenefitResult> resolveBenefits(Long effectiveTierId) {
		return benefitRepository.findByTierId(effectiveTierId).stream()
				.map(benefit -> handlerFactory.get(benefit.getBenefitType()).apply(benefit))
				.toList();
	}
}
