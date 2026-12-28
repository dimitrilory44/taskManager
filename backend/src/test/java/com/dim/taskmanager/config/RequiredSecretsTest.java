package com.dim.taskmanager.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.dim.taskmanager.auth.JWTProperties;

/** L'application ne doit pas démarrer avec un secret absent ou trop court. */
class RequiredSecretsTest {

	private static final String SECRET = "jwt.secret=cle-factice-reservee-aux-tests-0123456789";
	private static final String ADMIN_PASSWORD = "api.admin.password=admin-password";

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
		.withUserConfiguration(PropertiesConfig.class);

	@Test
	void should_Start_When_SecretsAreProvided() {
		contextRunner.withPropertyValues(SECRET, ADMIN_PASSWORD)
			.run(context -> assertThat(context).hasNotFailed());
	}

	@Test
	void should_Fail_When_JwtSecretIsEmpty() {
		contextRunner.withPropertyValues("jwt.secret=", ADMIN_PASSWORD)
			.run(context -> assertThat(context).getFailure().rootCause().hasMessageContaining("JWT_SECRET"));
	}

	@Test
	void should_Fail_When_AdminPasswordIsEmpty() {
		contextRunner.withPropertyValues(SECRET, "api.admin.password=")
			.run(context -> assertThat(context).getFailure().rootCause().hasMessageContaining("ADMIN_PASSWORD"));
	}

	@Configuration
	@EnableConfigurationProperties
	@Import({ JWTProperties.class, ApiProperties.class })
	static class PropertiesConfig {
	}
}
