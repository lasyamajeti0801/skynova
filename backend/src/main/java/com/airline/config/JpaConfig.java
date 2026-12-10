package com.airline.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA configuration enabling entity auditing timestamps.
 * Kept separate from the main application class to allow web slice tests (@WebMvcTest) to run cleanly.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
