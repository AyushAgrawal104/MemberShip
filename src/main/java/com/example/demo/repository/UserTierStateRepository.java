package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.UserTierState;

public interface UserTierStateRepository extends JpaRepository<UserTierState, Long> {
}
