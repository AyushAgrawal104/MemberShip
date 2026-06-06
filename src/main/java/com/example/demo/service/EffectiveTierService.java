package com.example.demo.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.MembershipTier;
import com.example.demo.entity.UserTierState;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MembershipTierRepository;
import com.example.demo.repository.UserTierStateRepository;

@Service
public class EffectiveTierService {
	private final MembershipTierRepository tierRepository;
	private final UserTierStateRepository stateRepository;

	public EffectiveTierService(MembershipTierRepository tierRepository, UserTierStateRepository stateRepository) {
		this.tierRepository = tierRepository;
		this.stateRepository = stateRepository;
	}

	@Transactional
	public UserTierState applyTierFloor(Long userId, Long purchasedTierId, Long earnedTierId) {
		Long effectiveTierId = highestRanked(List.of(purchasedTierId, earnedTierId));
		UserTierState state = stateRepository.findById(userId).orElseGet(() -> new UserTierState(userId));
		state.setPurchasedTierId(purchasedTierId);
		state.setEarnedTierId(earnedTierId);
		state.setEffectiveTierId(effectiveTierId);
		state.setLastEvaluatedAt(Instant.now());
		return stateRepository.save(state);
	}

	public MembershipTier effectiveTier(Long userId) {
		UserTierState state = stateRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("No tier state found for user " + userId));
		return tierRepository.findById(state.getEffectiveTierId())
				.orElseThrow(() -> new ResourceNotFoundException("Effective tier not found"));
	}

	private Long highestRanked(List<Long> tierIds) {
		return tierIds.stream()
				.distinct()
				.map(id -> tierRepository.findById(id)
						.orElseThrow(() -> new ResourceNotFoundException("Tier not found: " + id)))
				.max(Comparator.comparingInt((MembershipTier tier) -> tier.getRank()))
				.map(MembershipTier::getId)
				.orElseThrow(() -> new ResourceNotFoundException("No tiers available"));
	}
}
