package com.example.btapi.config;

import com.example.btapi.model.security.JwtAuthFilter;
import com.example.btapi.model.security.JwtService;
import com.example.btapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.http.HttpMethod.GET;
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder; // Injetado automaticamente do PasswordConfig

    @Bean
    public JwtAuthFilter jwtFilter() {
        return new JwtAuthFilter(jwtService, userService);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        // Passando o usuarioService diretamente no construtor da classe!
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(GET, "/api/v1/stops/**").permitAll()
                        .requestMatchers(GET, "/api/v1/coordinates/**").permitAll()
                        .requestMatchers( "/api/v1/buses/**").permitAll()
                        .requestMatchers(GET, "/api/v1/routes/**").permitAll()
                        .requestMatchers(GET, "/api/v1/schedules/**").permitAll()
                        .requestMatchers(GET, "/api/v1/bus-status/**").permitAll()
                        .requestMatchers( "/api/v1/drivers/**").permitAll()

                        .requestMatchers( "/api/v1/users/**").permitAll()

                        .requestMatchers("/api/v1/schedules/**").permitAll()
                        .requestMatchers("/api/v1/garages/**").hasAnyRole("ADMIN")
                        .requestMatchers("/api/v1/lojas/**").hasAnyRole("ADMIN")
                        .requestMatchers("/api/v1/colaboradores/**").hasAnyRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/v2/api-docs",
                "/v3/api-docs/**",
                "/configuration/ui",
                "/swagger-resources/**",
                "/configuration/security",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/webjars/**"
        );
    }
}
