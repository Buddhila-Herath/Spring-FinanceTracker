package com.application.stringapp.config;

import java.security.Provider;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.application.stringapp.service.MyUserDetailsService;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Configuration
@EnableWebSecurity
@AllArgsConstructor

public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity)throws Exception{
       return httpSecurity
            .csrf(c->c.disable())
            .sessionManagement(s->s.
                sessionCreationPolicy(SessionCreationPolicy.STATELESS))    
            .authorizeHttpRequests(r->r
                .requestMatchers("/login").permitAll()
                .anyRequest().authenticated())
            .authenticationProvider(authenticationProvider())
            .httpBasic(Customizer.withDefaults())
            .build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder(12);
        }
 

    @Bean
    public UserDetailsService userDetailsService(){
        return new MyUserDetailsService(passwordEncoder());
    }
    }

