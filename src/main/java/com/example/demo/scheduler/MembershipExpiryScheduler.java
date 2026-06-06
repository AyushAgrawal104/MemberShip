package com.example.demo.scheduler;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.SubscriptionStatus;
import com.example.demo.repository.SubscriptionRepository;

@Component
public class MembershipExpiryScheduler {
	private final SubscriptionRepository subscriptionRepository;

	public MembershipExpiryScheduler(SubscriptionRepository subscriptionRepository) {
		this.subscriptionRepository = subscriptionRepository;
	}

	@Transactional
	@Scheduled(fixedDelayString = "PT1H")
	public void expireMemberships() {
		subscriptionRepository.findByStatusAndExpiryDateBefore(SubscriptionStatus.ACTIVE, LocalDate.now())
				.forEach(subscription -> {
					subscription.setStatus(SubscriptionStatus.EXPIRED);
					subscriptionRepository.save(subscription);
				});
	}
}
