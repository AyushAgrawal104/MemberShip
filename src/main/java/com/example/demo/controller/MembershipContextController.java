package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.MembershipContext;
import com.example.demo.service.MembershipContextService;

@RestController
public class MembershipContextController {
	private final MembershipContextService contextService;

	public MembershipContextController(MembershipContextService contextService) {
		this.contextService = contextService;
	}

	@GetMapping("/users/{userId}/membership-context")
	MembershipContext context(@PathVariable("userId") Long userId) {
		return contextService.contextFor(userId);
	}
}
