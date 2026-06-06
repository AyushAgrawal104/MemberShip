package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.MembershipOffering;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.MembershipOfferingRepository;

@RestController
@RequestMapping("/membership-offerings")
public class OfferingController {
	private final MembershipOfferingRepository offeringRepository;

	public OfferingController(MembershipOfferingRepository offeringRepository) {
		this.offeringRepository = offeringRepository;
	}

	@GetMapping
	List<MembershipOffering> all() {
		return offeringRepository.findByActiveTrue();
	}

	@GetMapping("/{id}")
	MembershipOffering one(@PathVariable("id") Long id) {
		return offeringRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Offering not found: " + id));
	}
}
