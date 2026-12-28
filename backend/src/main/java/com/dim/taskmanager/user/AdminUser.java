package com.dim.taskmanager.user;

import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@ConfigurationProperties(prefix = "admin")
public class AdminUser {
	private String userName;

	private String email;

	@NotBlank(message = "est obligatoire (variable ADMIN_PASSWORD)")
	private String password;

	private String role;
}