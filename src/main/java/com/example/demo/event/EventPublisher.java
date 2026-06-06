package com.example.demo.event;

import java.util.concurrent.BlockingQueue;

import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
	private final BlockingQueue<OrderCompletedEvent> queue;

	public EventPublisher(BlockingQueue<OrderCompletedEvent> queue) {
		this.queue = queue;
	}

	public void publish(OrderCompletedEvent event) {
		try {
			queue.put(event);
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while publishing order completed event", exception);
		}
	}
}
