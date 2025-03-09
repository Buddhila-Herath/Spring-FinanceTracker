package com.application.stringapp.filter;
import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.repository.UserRepository;
import com.application.stringapp.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@AllArgsConstructor
public class JWTFilter extends OncePerRequestFilter {

  private final JWTService jwtService;
  private final UserRepository userRepository;

  @Override
  protected void doFilterInternal(
    @NonNull HttpServletRequest request,
    @NonNull HttpServletResponse response,
    @NonNull FilterChain filterChain
  ) throws ServletException, IOException {
    
    String jwtToken = jwtService.extractJwtFromCookie(request);

    if (jwtToken == null || jwtToken.isEmpty()) {
      filterChain.doFilter(request, response);
      return;
    }

    try {
      String username = jwtService.getusername(jwtToken);

      if (username == null) {
        filterChain.doFilter(request, response);
        return;
      }

      UserEntity userData = userRepository.findByUsername(username).orElse(null);
      if (userData == null) {
        filterChain.doFilter(request, response);
        return;
      }

      if (SecurityContextHolder.getContext().getAuthentication() == null) {
        UserDetails userDetails = User.builder()
          .username(userData.getUsername())
          .password(userData.getPassword())
          .roles(userData.getRole())
          .build();

        UsernamePasswordAuthenticationToken authenticationToken =
          new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities()
          );

        authenticationToken.setDetails(
          new WebAuthenticationDetailsSource().buildDetails(request)
        );
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
      }

    } catch (Exception e) {
      System.out.println(" JWT Filter: Authentication Failed - " + e.getMessage());
    }

    filterChain.doFilter(request, response);
  }
}
