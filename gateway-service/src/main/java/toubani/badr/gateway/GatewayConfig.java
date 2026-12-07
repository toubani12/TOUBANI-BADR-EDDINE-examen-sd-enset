package toubani.badr.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Routes statiques vers les micro-services enregistres dans Eureka (lb:// = load balancing cote client).
 * Le jeton JWT (header Authorization) est transmis tel quel aux services, qui le valident eux-memes.
 */
@Configuration
public class GatewayConfig {

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("beneficiary-service", r -> r.path("/api/beneficiaries/**").uri("lb://BENEFICIARY-SERVICE"))
                .route("transfer-service", r -> r.path("/api/transfers/**").uri("lb://TRANSFER-SERVICE"))
                .route("chatbot-service", r -> r.path("/api/chat/**").uri("lb://CHATBOT-SERVICE"))
                .build();
    }

    @Bean
    CorsWebFilter corsWebFilter(@Value("${bank.cors.allowed-origins:http://localhost:4200}") List<String> origins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return new CorsWebFilter(source);
    }
}
