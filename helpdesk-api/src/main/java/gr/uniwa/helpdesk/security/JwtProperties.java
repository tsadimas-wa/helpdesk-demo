package gr.uniwa.helpdesk.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Type-safe ρυθμίσεις από το application.yaml (helpdesk.jwt.*). */
@ConfigurationProperties(prefix = "helpdesk.jwt")
public record JwtProperties(String secret, Duration ttl) { }
