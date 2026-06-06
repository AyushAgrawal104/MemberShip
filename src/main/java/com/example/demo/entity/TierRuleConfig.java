package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class TierRuleConfig {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	private Long tierId;

	@Enumerated(EnumType.STRING)
	private RuleType ruleType;

	@NotBlank
	@Column(name = "rule_operator")
	private String operator;

	@NotBlank
	@Column(name = "rule_value")
	private String value;

	public TierRuleConfig(Long tierId, RuleType ruleType, String operator, String value) {
		this.tierId = tierId;
		this.ruleType = ruleType;
		this.operator = operator;
		this.value = value;
	}
}
