package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class TierBenefit {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	private Long tierId;

	@Enumerated(EnumType.STRING)
	private BenefitType benefitType;

	@Enumerated(EnumType.STRING)
	private ScopeType scopeType;

	private String scopeId;

	@Lob
	private String configJson;

	public TierBenefit(Long tierId, BenefitType benefitType, ScopeType scopeType, String scopeId, String configJson) {
		this.tierId = tierId;
		this.benefitType = benefitType;
		this.scopeType = scopeType;
		this.scopeId = scopeId;
		this.configJson = configJson;
	}
}
