package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.DemoUser;

public interface DemoUserRepository extends JpaRepository<DemoUser, Long> {
}
