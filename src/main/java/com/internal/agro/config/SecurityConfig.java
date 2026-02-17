package com.internal.agro.config;

import com.internal.agro.util.JwtAuthConverter;
import com.internal.agro.util.ProfileAutoCreateFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final ProfileAutoCreateFilter profileAutoCreateFilter;
    private final JwtAuthConverter jwtAuthConverter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/ws/**",
                                "/"
                        ).permitAll()
                        .requestMatchers(
                                "/api/v1/products/published",
                                "/api/v1/products/top-by-categories",
                                "/api/v1/products/search",
                                "/api/v1/products/slug/**",
                                "/api/v1/products/id/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/v1/categories",
                                "/api/v1/categories/tree",
                                "/api/v1/categories/top",
                                "/api/v1/categories/list/with-attributes"
                        ).permitAll()

                        .requestMatchers("/api/v1/analytics/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/v1/rating/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/v1/favorites/count/*").permitAll()

                        .requestMatchers(
                                "/api/v1/farmer/all",
                                "/api/v1/farmer/{id}"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/support/tickets").permitAll()

                        .requestMatchers(
                                "/api/v1/products/**"
                        ).hasRole("FARMER")

                        .requestMatchers(
                                "api/v1/returns"
                        ).hasRole("CUSTOMER")

                        .requestMatchers(HttpMethod.POST, "/api/v1/farmer").hasRole("CUSTOMER")
                        .requestMatchers("/api/v1/farmer/**").hasRole("FARMER")
                        .requestMatchers("/api/v1/campaigns/**").hasRole("FARMER")
                        .requestMatchers("/api/v1/sales/**").hasRole("FARMER")
                        .requestMatchers("/api/v1/metrics/**").hasRole("FARMER")
                        .requestMatchers("/api/v1/customer/**", "/api/v1/cart/**", "/api/v1/addresses/**").authenticated()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter))
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterAfter(profileAutoCreateFilter, BearerTokenAuthenticationFilter.class);

        return http.build();
    }
}
