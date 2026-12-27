package com.dim.taskmanager.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Validated
@Component
@ConfigurationProperties(prefix = "jwt")
public class JWTProperties {
    
    @NotNull
    @Size(min = 32, message = "doit contenir au moins 32 caractères (variable JWT_SECRET)")
    private String secret;
    
    private long expiration;
}
