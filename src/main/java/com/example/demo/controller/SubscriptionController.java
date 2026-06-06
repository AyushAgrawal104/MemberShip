package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ChangeOfferingRequest;
import com.example.demo.dto.SubscribeRequest;
import com.example.demo.entity.Subscription;
import com.example.demo.service.SubscriptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {
	private final SubscriptionService subscriptionService;

	public SubscriptionController(SubscriptionService subscriptionService) {
		this.subscriptionService = subscriptionService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Subscription subscribe(@Valid @RequestBody SubscribeRequest request) {
		return subscriptionService.subscribe(request.userId(), request.offeringId());
	}

	@PutMapping("/{id}/upgrade")
	Subscription upgrade(@PathVariable("id") Long id, @Valid @RequestBody ChangeOfferingRequest request) {
		return subscriptionService.upgrade(id, request.offeringId());
	}

	@PutMapping("/{id}/downgrade")
	Subscription downgrade(@PathVariable("id") Long id, @Valid @RequestBody ChangeOfferingRequest request) {
		return subscriptionService.downgrade(id, request.offeringId());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void cancel(@PathVariable("id") Long id) {
		subscriptionService.cancel(id);
	}

	@GetMapping("/users/{userId}")
	List<Subscription> status(@PathVariable("userId") Long userId) {
		return subscriptionService.userSubscriptions(userId);
	}
}
