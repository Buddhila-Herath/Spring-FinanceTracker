package com.application.stringapp.filter;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User.UserBuilder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.repository.UserRepository;
import com.application.stringapp.service.JWTService;
import com.mongodb.lang.NonNull;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@Component
public class JWTFilter extends OncePerRequestFilter{

        private final JWTService jwtService;
        private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull FilterChain filterChain)
            throws ServletException, IOException {
        String authorization= request.getHeader("Authorization");
        if(authorization==null){
            filterChain.doFilter(request, response);
            return;
        };
       

        if(!authorization.startsWith("Bearer")){
            filterChain.doFilter(request, response);
            return;
        }
        String jwt_token = authorization.split(" ")[1];
        String username = jwtService.getusername(jwt_token);

        if(username==null){
            filterChain.doFilter(request, response);
            return;
        }

        UserEntity userData=userRepository.findByUsername(username).orElse(null);

        if(userData==null){
            filterChain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return; // Ensure we return after forwarding the request
        }
                
            UserDetails userDetails = User.builder()
        .username(userData.getUsername())
        .password(userData.getPassword())
        .roles("USER") // Add a role
        .build();



        UsernamePasswordAuthenticationToken token= new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
        // System.out.println(authorization);
        token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
        SecurityContextHolder.getContext().setAuthentication(token);
        
        System.out.println(jwt_token);
        filterChain.doFilter(request, response);
        // throw new UnsupportedOperationException("Unimplemented method 'doFilterInternal'");
    }

}
