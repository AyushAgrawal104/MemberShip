package com.example.demo.config;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.event.OrderCompletedEvent;

@Configuration
public class EventQueueConfig {
	@Bean
	BlockingQueue<OrderCompletedEvent> orderCompletedQueue() {
		return new LinkedBlockingQueue<>();
	}
}
