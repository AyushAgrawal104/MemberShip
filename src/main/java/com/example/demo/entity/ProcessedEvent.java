package com.example.demo.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class ProcessedEvent {
	@Id
	private String eventId;

	private Instant processedAt;

	public ProcessedEvent(String eventId, Instant processedAt) {
		this.eventId = eventId;
		this.processedAt = processedAt;
	}
}
