package com.iiitb.academicerp.placement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.academicerp.placement.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final ObjectMapper objectMapper;
    private final Set<String> adminEmails;
    private final String frontendUrl;

    public SecurityConfig(
            ObjectMapper objectMapper,
            @Value("${app.admin.emails:}") String rawAdminEmails,
            @Value("${app.frontend.url:http://localhost:5173}") String frontendUrl
    ) {
        this.objectMapper = objectMapper;
        this.frontendUrl = frontendUrl;
        this.adminEmails = Arrays.stream(rawAdminEmails.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ClientRegistrationRepository clientRegistrationRepository
    ) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/oauth2/**", "/login/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/student/**").hasRole("USER")
                        .requestMatchers("/api/auth/**").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) -> writeJsonError(
                                res,
                                HttpStatus.UNAUTHORIZED,
                                "Authentication required. Please sign in with Google.",
                                req.getRequestURI()
                        ))
                        .accessDeniedHandler((req, res, accessEx) -> writeJsonError(
                                res,
                                HttpStatus.FORBIDDEN,
                                "Access denied: your role is not permitted to access this endpoint.",
                                req.getRequestURI()
                        ))
                )
                .oauth2Login(oauth -> oauth
                        .authorizationEndpoint(endpoint -> endpoint
                                .authorizationRequestResolver(
                                        accountChooserResolver(clientRegistrationRepository)
                                )
                        )
                        .userInfoEndpoint(userInfo -> userInfo
                                .userAuthoritiesMapper(googleRoleAuthoritiesMapper())
                        )
                        .successHandler((req, res, auth) -> res.sendRedirect(frontendUrl))
                        .failureHandler((req, res, ex) -> {
                            String encoded = URLEncoder.encode(
                                    "Google OAuth sign-in failed: " + ex.getMessage(),
                                    StandardCharsets.UTF_8
                            );
                            res.sendRedirect(frontendUrl + "/?error=" + encoded);
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((req, res, auth) -> {
                            res.setStatus(HttpServletResponse.SC_OK);
                            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            res.getWriter().write("{\"message\":\"Signed out successfully.\"}");
                        })
                );

        return http.build();
    }

    @Bean
    public GrantedAuthoritiesMapper googleRoleAuthoritiesMapper() {
        return authorities -> {
            Set<GrantedAuthority> mapped = new HashSet<>();
            String email = null;

            for (GrantedAuthority authority : authorities) {
                if (authority instanceof OidcUserAuthority oidcAuth) {
                    Object attrEmail = oidcAuth.getAttributes().get("email");
                    email = attrEmail != null ? attrEmail.toString() : oidcAuth.getIdToken().getEmail();
                } else if (authority instanceof OAuth2UserAuthority oauth2Auth) {
                    Object attrEmail = oauth2Auth.getAttributes().get("email");
                    if (attrEmail != null) {
                        email = attrEmail.toString();
                    }
                }
            }

            if (email != null && adminEmails.contains(email.trim().toLowerCase(Locale.ROOT))) {
                mapped.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            } else {
                mapped.add(new SimpleGrantedAuthority("ROLE_USER"));
            }
            return mapped;
        };
    }

    private OAuth2AuthorizationRequestResolver accountChooserResolver(
            ClientRegistrationRepository repo
    ) {
        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(repo, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(customizer ->
                customizer.additionalParameters(params -> params.put("prompt", "select_account"))
        );
        return resolver;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private void writeJsonError(
            HttpServletResponse res,
            HttpStatus status,
            String message,
            String path
    ) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponseDTO body = new ErrorResponseDTO(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                null
        );
        objectMapper.writeValue(res.getOutputStream(), body);
    }
}
