package com.example.demo.event;

import java.util.concurrent.BlockingQueue;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.example.demo.service.EventProcessingService;

@Component
public class MembershipEventConsumer {
	private final BlockingQueue<OrderCompletedEvent> queue;
	private final EventProcessingService processingService;

	public MembershipEventConsumer(BlockingQueue<OrderCompletedEvent> queue, EventProcessingService processingService) {
		this.queue = queue;
		this.processingService = processingService;
	}

	@EventListener(ApplicationReadyEvent.class)
	void start() {
		Thread consumer = new Thread(this::consume, "membership-event-consumer");
		consumer.setDaemon(true);
		consumer.start();
	}

	private void consume() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				processingService.process(queue.take());
			}
			catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
			}
			catch (RuntimeException exception) {
				// Keep the background consumer alive when one event fails.
			}
		}
	}
}
