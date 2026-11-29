package com.planora.backend.common.security;

import com.planora.backend.auth.security.oauth2.GoogleAuthProperties;
import com.planora.backend.auth.security.oauth2.GoogleLoginSuccessHandler;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(GoogleAuthProperties.class)
public class SecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(
        HttpSecurity http,
        JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        http
            .securityMatcher("/api/**")
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.requireCsrfProtectionMatcher(
                new AndRequestMatcher(
                    CsrfFilter.DEFAULT_CSRF_MATCHER,
                    PathPatternRequestMatcher.withDefaults()
                        .matcher("/api/auth/google/**")
                )
            ))
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(
                    new BearerTokenAuthenticationEntryPoint()
                )
                .accessDeniedHandler(
                    new BearerTokenAccessDeniedHandler()
                )
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/google/csrf"
                ).permitAll()
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/auth/email-verification/confirm",
                    "/api/auth/email-verification/resend",
                    "/api/auth/google/session",
                    "/api/auth/username-suggestions"
                ).permitAll()
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/currencies",
                    "/api/currencies/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/complete-registration"
                ).hasAuthority("TOKEN_ONBOARDING")
                .anyRequest().hasAuthority("TOKEN_ACCESS")
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter
                    ))
            );

        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain googleSecurity(
        HttpSecurity http,
        GoogleLoginSuccessHandler successHandler,
        GoogleAuthProperties properties
    ) throws Exception {
        http
            .securityMatcher(
                "/oauth2/**",
                "/login/oauth2/**"
            )
            .authorizeHttpRequests(auth ->
                auth.anyRequest().permitAll()
            )
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            )
            .oauth2Login(oauth2 -> oauth2
                .successHandler(successHandler)
                .failureHandler((request, response, exception) -> {
                    var session = request.getSession(false);
                    if (session != null) {
                        session.invalidate();
                    }
                    response.sendRedirect(
                        properties.frontendOrigin()
                            + "/auth/google/callback?error=google_auth_failed"
                    );
                })
            );

        return http.build();
    }

    @Bean
    @Order(3)
    SecurityFilterChain fallbackSecurity(
        HttpSecurity http
    ) throws Exception {

        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/error").permitAll()
            .anyRequest().denyAll()
        );

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
        GoogleAuthProperties properties
    ) {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
            List.of(properties.frontendOrigin())
        );
        config.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        config.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        config.setAllowCredentials(false);

        CorsConfiguration googleConfig =
            new CorsConfiguration(config);

        googleConfig.setAllowCredentials(true);
        googleConfig.addAllowedHeader("X-CSRF-TOKEN");

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/api/auth/google/**", googleConfig);

        source.registerCorsConfiguration("/api/**", config);

        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories
            .createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
        UserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

}
