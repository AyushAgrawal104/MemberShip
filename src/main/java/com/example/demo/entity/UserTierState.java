package com.example.demo.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class UserTierState {
	@Id
	private Long userId;

	private Long purchasedTierId;
	private Long earnedTierId;
	private Long effectiveTierId;
	private Instant lastEvaluatedAt;

	@Version
	private Long version;

	public UserTierState(Long userId) {
		this.userId = userId;
	}
}
