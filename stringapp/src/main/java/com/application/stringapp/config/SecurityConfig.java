package com.application.stringapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.application.stringapp.filter.JWTFilter;
import com.application.stringapp.repository.UserRepository;
import com.application.stringapp.service.MyUserDetailsService;

import lombok.AllArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final JWTFilter jwtFilter;
    private final UserRepository userRepository;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity,
            DaoAuthenticationProvider authenticationProvider)
            throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "api/v1/auth/login", "api/v1/auth/register").permitAll()
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider) // Injected correctly
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults())
                .cors(Customizer.withDefaults())
                .build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new MyUserDetailsService(userRepository);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}

// package com.application.stringapp.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.authentication.AuthenticationManager;
// import
// org.springframework.security.authentication.dao.DaoAuthenticationProvider;
// import
// org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
// import
// org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import
// org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.web.SecurityFilterChain;
// import
// org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// import com.application.stringapp.filter.JWTFilter;
// import com.application.stringapp.repository.UserRepository;
// import com.application.stringapp.service.MyUserDetailsService;
// import lombok.AllArgsConstructor;

// @Configuration
// @EnableWebSecurity
// @AllArgsConstructor

// public class SecurityConfig {

// private final UserRepository userRepository;
// private final JWTFilter jwtFilter;

// @Bean
// public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity,
// DaoAuthenticationProvider authenticationProvider) throws Exception {
// return httpSecurity
// .csrf(csrf -> csrf.disable())
// .sessionManagement(s ->
// s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
// .authorizeHttpRequests(auth -> auth
// .requestMatchers("/login", "api/v1/auth/login",
// "api/v1/auth/register").permitAll()
// .requestMatchers("/admin/**").hasAuthority("ADMIN") // Admin-only access
// .anyRequest().authenticated())
// .authenticationProvider(authenticationProvider) // Keep authentication
// provider
// .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
// .build();
// }

// @Bean
// public DaoAuthenticationProvider authenticationProvider(UserDetailsService
// userDetailsService,
// PasswordEncoder passwordEncoder) {
// DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
// authProvider.setUserDetailsService(userDetailsService);
// authProvider.setPasswordEncoder(passwordEncoder);
// return authProvider;
// }

// @Bean
// public PasswordEncoder passwordEncoder() {
// return new BCryptPasswordEncoder(12);
// }

// @Bean
// public UserDetailsService userDetailsService() {
// return new MyUserDetailsService(userRepository);
// }

// @Bean
// public AuthenticationManager
// authenticationManager(AuthenticationConfiguration configuration) throws
// Exception {
// return configuration.getAuthenticationManager();
// }
// }
