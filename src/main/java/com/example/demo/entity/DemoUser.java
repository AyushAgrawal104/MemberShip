package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class DemoUser {
	@Id
	private Long id;

	@NotBlank
	private String name;

	@Email
	private String email;

	private String city;

	public DemoUser(Long id, String name, String email, String city) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.city = city;
	}
}
