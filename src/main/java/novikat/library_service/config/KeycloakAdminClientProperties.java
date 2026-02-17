package novikat.library_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "keycloak.admin")
public record KeycloakAdminClientProperties(
        String serverUri,
        String realm,
        String clientId,
        String clientSecret
) {
}
