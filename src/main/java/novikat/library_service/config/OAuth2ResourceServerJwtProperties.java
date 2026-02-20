package novikat.library_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.security.oauth2.resourceserver.jwt")
public record OAuth2ResourceServerJwtProperties(
        String issuerUri
) {
}
