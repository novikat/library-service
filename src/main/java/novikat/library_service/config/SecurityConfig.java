package novikat.library_service.config;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.enums.Role;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.List;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.withDefaults;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(OAuth2ResourceServerJwtProperties.class)
@RequiredArgsConstructor
public class SecurityConfig {

    private final OAuth2ResourceServerJwtProperties properties;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        PathPatternRequestMatcher.Builder path = withDefaults().basePath("/api");
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .oauth2ResourceServer(configurer ->
                        configurer.jwt(jwtConfigurer ->
                                jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers(
                                        path.matcher(HttpMethod.POST, "/accounts/admin"),
                                        path.matcher(HttpMethod.GET, "/books/admin")
                                )
                                .hasRole(Role.ADMIN.name())
                                .requestMatchers(
                                        path.matcher(HttpMethod.GET, "/accounts"),
                                        path.matcher(HttpMethod.PUT, "/accounts/{id}/role"),
                                        path.matcher(HttpMethod.POST, "/authors"),
                                        path.matcher(HttpMethod.PUT, "/authors/{id}"),
                                        path.matcher(HttpMethod.DELETE, "/authors/{id}"),
                                        path.matcher(HttpMethod.POST, "/books"),
                                        path.matcher(HttpMethod.PUT, "/books/{id}"),
                                        path.matcher(HttpMethod.DELETE, "/books/{id}"),
                                        path.matcher(HttpMethod.POST, "/categories"),
                                        path.matcher(HttpMethod.PUT, "/categories/{id}"),
                                        path.matcher(HttpMethod.DELETE, "/categories/{id}")
                                )
                                .hasRole(Role.ADMIN.name())
                                .requestMatchers(path.matcher(HttpMethod.PUT, "/accounts/{id}"))
                                .hasAnyRole(Role.ADMIN.name(), Role.USER.name())
                                .requestMatchers(
                                        path.matcher(HttpMethod.GET, "/accounts/{id}/favorites"),
                                        path.matcher(HttpMethod.POST, "/accounts/{id}/favorites"),
                                        path.matcher(HttpMethod.DELETE, "/accounts/{id}/favorites"),
                                        path.matcher(HttpMethod.POST, "/reviews")
                                )
                                .hasRole(Role.USER.name())
                                .requestMatchers(
                                        path.matcher(HttpMethod.DELETE, "/reviews/{id}")
                                )
                                .hasAnyRole(Role.USER.name(), Role.MODERATOR.name())
                                .anyRequest()
                                .permitAll()
                )
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setPrincipalClaimName("preferred_username");
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<String> roles = (List<String>) jwt.getClaimAsMap("realm_access").get("roles");
            return roles.stream()
                    .filter(role -> role.startsWith("ROLE_"))
                    .map(SimpleGrantedAuthority::new)
                    .map(GrantedAuthority.class::cast)
                    .toList();
        });

        return converter;
    }

    @Bean
    JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withIssuerLocation(properties.issuerUri())
                .restOperations(new RestTemplateBuilder().build())
                .build();
    }
}
