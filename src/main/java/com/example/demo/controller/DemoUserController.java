package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.DemoUser;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.DemoUserRepository;

@RestController
@RequestMapping("/users")
public class DemoUserController {
	private final DemoUserRepository userRepository;

	public DemoUserController(DemoUserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping
	List<DemoUser> all() {
		return userRepository.findAll();
	}

	@GetMapping("/{userId}")
	DemoUser one(@PathVariable("userId") Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Demo user not found: " + userId));
	}
}
