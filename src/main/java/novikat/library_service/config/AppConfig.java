package novikat.library_service.config;

import com.nimbusds.oauth2.sdk.GrantType;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableDiscoveryClient
@EnableConfigurationProperties(KeycloakAdminClientProperties.class)
@EnableScheduling
@RequiredArgsConstructor
public class AppConfig {

    private final KeycloakAdminClientProperties properties;

    @Bean
    public Keycloak keycloak() {
        return KeycloakBuilder.builder()
                .clientId(properties.clientId())
                .clientSecret(properties.clientSecret())
                .serverUrl(properties.serverUri())
                .realm(properties.realm())
                .grantType(GrantType.CLIENT_CREDENTIALS.getValue())
                .build();
    }

    //TODO remove later
 /*   @Bean
    public RestTemplate restTemplate(){
        return new RestTemplateBuilder()
                .rootUri("http://localhost:8081")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                .build();
    }*/
}
