package com.example.OnePmo.security;

import com.example.OnePmo.handler.AuthenticationSuccessHandler;
import com.example.OnePmo.handler.CustomLogoutSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new AuthenticationSuccessHandler();
    }

    @Bean
    public CustomLogoutSuccessHandler logoutSuccessHandler() {
        return new CustomLogoutSuccessHandler();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Remain permit all for CORS
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/oauth2/**", "/login/**").permitAll() // POSSIBLY NOT NEEDED
                        .requestMatchers(HttpMethod.GET, "/users/all").permitAll() // TMP
                        .requestMatchers(HttpMethod.POST, "/{companyId}/email/generate").permitAll() // TMP
                        .requestMatchers(HttpMethod.POST, "/api/summary/generate").permitAll() // TMP
                        // Company API Paths
                        .requestMatchers(HttpMethod.GET, "/company").authenticated()
                        .requestMatchers(HttpMethod.GET, "/company/{id}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/company/{id}/users").authenticated()
                        .requestMatchers(HttpMethod.POST, "/company").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/company/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/company/{id}/members").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/company/{id}/admin").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/company/{id}").authenticated()
                        // Project API Paths
                        .requestMatchers(HttpMethod.GET, "/{companyId}/projects").authenticated()
                        .requestMatchers(HttpMethod.POST, "/{companyId}/projects").authenticated()
                        .requestMatchers(HttpMethod.GET, "/{companyId}/projects/{id}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/{companyId}/projects/{id}/users").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/{companyId}/projects/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/{companyId}/projects/{id}").authenticated()
                        // Department API Paths
                        .requestMatchers(HttpMethod.GET, "/{companyId}/departments").authenticated()
                        .requestMatchers(HttpMethod.POST, "/{companyId}/departments").authenticated()
                        .requestMatchers(HttpMethod.GET, "/{companyId}/departments/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/{companyId}/departments/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/{companyId}/departments/{id}").authenticated()
                        // Task API Paths
                        .requestMatchers(HttpMethod.GET, "/projects/{projectId}/tasks").authenticated()
                        .requestMatchers(HttpMethod.POST, "/projects/{projectId}/tasks").authenticated()
                        .requestMatchers(HttpMethod.GET, "/projects/{projectId}/tasks/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/projects/{projectId}/tasks/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/projects/{projectId}/tasks/{id}").authenticated()
                        // Comment API Paths
                        .requestMatchers(HttpMethod.GET, "/tasks/{taskId}/comments").authenticated()
                        .requestMatchers(HttpMethod.POST, "/tasks/{taskId}/comments").authenticated()
                        .requestMatchers(HttpMethod.GET, "/tasks/{taskId}/comments/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/tasks/{taskId}/comments/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/tasks/{taskId}/comments/{id}").authenticated()
                        // Transcript API Paths
                        .requestMatchers(HttpMethod.GET, "/projects/{projectId}/transcripts").authenticated()
                        .requestMatchers(HttpMethod.POST, "/projects/{projectId}/transcripts").authenticated()
                        .requestMatchers(HttpMethod.GET, "/projects/{projectId}/transcripts/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/projects/{projectId}/transcripts/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/projects/{projectId}/transcripts/{id}").authenticated()
                        // User API Paths
                        .requestMatchers(HttpMethod.GET, "/users/search").authenticated()
                        .requestMatchers(HttpMethod.GET, "/users/id/{id}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/users/email/{email}").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/users/{id}/department").authenticated()
                        .requestMatchers(HttpMethod.GET, "/users/me").authenticated()
                        // Google Calender API Paths
                        .requestMatchers(HttpMethod.POST, "/calendar/meeting").authenticated()
                        .requestMatchers(HttpMethod.POST, "/calendar/meeting/suggest").authenticated()
                        .anyRequest().authenticated()  // All other requests require authentication
                )
                .oauth2Login(oauth2login -> oauth2login
                        .successHandler(authenticationSuccessHandler())
                        .failureUrl("/login?error=true"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(logoutSuccessHandler())
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                );
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Collections.singletonList("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Apply to all paths for now
        return source;
    }

    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(ClientRegistrationRepository clientRegistrationRepository, OAuth2AuthorizedClientRepository authorizedClientRepository) {

        OAuth2AuthorizedClientProvider authorizedClientProvider =
                OAuth2AuthorizedClientProviderBuilder.builder()
                        .authorizationCode()
                        .refreshToken()
                        .build();

        DefaultOAuth2AuthorizedClientManager authorizedClientManager =
                new DefaultOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientRepository);

        authorizedClientManager.setAuthorizedClientProvider(authorizedClientProvider);
        return authorizedClientManager;
    }
}

