package com.example.demo.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.MembershipTier;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MembershipTierRepository;

@RestController
@RequestMapping("/tiers")
public class TierController {
	private final MembershipTierRepository tierRepository;

	public TierController(MembershipTierRepository tierRepository) {
		this.tierRepository = tierRepository;
	}

	@GetMapping
	List<MembershipTier> all() {
		return tierRepository.findAll().stream().sorted(Comparator.comparingInt((MembershipTier tier) -> tier.getRank()))
				.toList();
	}

	@GetMapping("/{id}")
	MembershipTier one(@PathVariable("id") Long id) {
		return tierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tier not found: " + id));
	}
}
