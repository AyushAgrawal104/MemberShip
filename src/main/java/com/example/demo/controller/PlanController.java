package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.MembershipPlan;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MembershipPlanRepository;

@RestController
@RequestMapping("/plans")
public class PlanController {
	private final MembershipPlanRepository planRepository;

	public PlanController(MembershipPlanRepository planRepository) {
		this.planRepository = planRepository;
	}

	@GetMapping
	List<MembershipPlan> all() {
		return planRepository.findAll();
	}

	@GetMapping("/{id}")
	MembershipPlan one(@PathVariable("id") Long id) {
		return planRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + id));
	}
}
