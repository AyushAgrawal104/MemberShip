package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Subscription;
import com.example.demo.entity.SubscriptionStatus;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
	Optional<Subscription> findTopByUserIdAndStatusOrderByStartDateDesc(Long userId, SubscriptionStatus status);
	List<Subscription> findByStatusAndExpiryDateBefore(SubscriptionStatus status, LocalDate date);
	List<Subscription> findByUserIdOrderByStartDateDesc(Long userId);
}
