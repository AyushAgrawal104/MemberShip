package com.example.demo.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class MembershipOffering {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	private Long planId;

	@NotNull
	private Long tierId;

	@DecimalMin("0.0")
	private BigDecimal price;

	private boolean active;

	public MembershipOffering(Long planId, Long tierId, BigDecimal price, boolean active) {
		this.planId = planId;
		this.tierId = tierId;
		this.price = price;
		this.active = active;
	}
}
