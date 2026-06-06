package com.example.demo.controller;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.OrderCompletedRequest;
import com.example.demo.event.EventPublisher;
import com.example.demo.event.OrderCompletedEvent;

import jakarta.validation.Valid;

@RestController
public class OrderEventController {
	private final EventPublisher publisher;

	public OrderEventController(EventPublisher publisher) {
		this.publisher = publisher;
	}

	@PostMapping("/events/order-completed")
	@ResponseStatus(HttpStatus.ACCEPTED)
	void publishOrderCompleted(@Valid @RequestBody OrderCompletedRequest request) {
		publisher.publish(new OrderCompletedEvent(UUID.randomUUID().toString(), request.orderId(), request.userId(),
				request.amount(), Instant.now()));
	}
}
