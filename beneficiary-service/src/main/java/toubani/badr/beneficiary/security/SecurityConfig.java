package toubani.badr.beneficiary.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import toubani.badr.common.security.KeycloakJwtConverter;

/**
 * Resource server OAuth2 : chaque requete doit porter un JWT signe par Keycloak (realm bank-realm).
 * Les roles du realm (USER, ADMIN) sont controles methode par methode avec @PreAuthorize.
 * Les endpoints MCP (/sse, /mcp/**) restent ouverts pour chatbot-service sur le reseau interne (non routes par la gateway).
 * bank.security.enabled=false desactive la securite (tests locaux sans Keycloak).
 */
@Configuration
public class SecurityConfig {

    @Configuration
    @EnableMethodSecurity
    @ConditionalOnProperty(name = "bank.security.enabled", havingValue = "true", matchIfMissing = true)
    static class Secured {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            return http
                    .csrf(csrf -> csrf.disable())
                    .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/actuator/**", "/sse", "/mcp/**").permitAll()
                            .anyRequest().authenticated())
                    .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtConverter())))
                    .build();
        }
    }

    @Configuration
    @ConditionalOnProperty(name = "bank.security.enabled", havingValue = "false")
    static class Open {

        @Bean
        SecurityFilterChain openFilterChain(HttpSecurity http) throws Exception {
            return http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(a -> a.anyRequest().permitAll()).build();
        }
    }
}
