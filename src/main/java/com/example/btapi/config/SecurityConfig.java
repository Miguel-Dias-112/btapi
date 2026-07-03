package com.example.btapi.config;

import com.example.btapi.model.security.JwtAuthFilter;
import com.example.btapi.model.security.JwtService;
import com.example.btapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public JwtAuthFilter jwtFilter() {
        return new JwtAuthFilter(jwtService, userService);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth


                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        .requestMatchers("/api/v1/users/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/v1/stops/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/coordinates/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/routes/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/schedules/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/buses/**").permitAll()


                        .requestMatchers("/api/v1/stops/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/coordinates/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/routes/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/schedules/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/bus-status/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/drivers/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/buses/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/garages/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/bus-status/**").hasRole("ADMIN")

                        // Qualquer outra requisição exige autenticação
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}