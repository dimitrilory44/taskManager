package com.dim.taskmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import com.dim.taskmanager.user.AdminUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Validated
@Component
@ConfigurationProperties(prefix = "api")
public class ApiProperties {

	private String prefix;
	
	private String version;
	
	@Valid
	@NotNull
	private AdminUser admin;
}
