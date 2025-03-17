package com.application.stringapp.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.application.stringapp.dto.LoginRequestDTO;
import com.application.stringapp.dto.LoginResponseDTO;
import com.application.stringapp.dto.RegisterRequstDTO;
import com.application.stringapp.dto.RegisterresponseDTO;
import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.service.AuthService;
import com.application.stringapp.service.JWTService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

//email service

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JWTService jwtService;

    @PostMapping("/register")
    public ResponseEntity<RegisterresponseDTO> register(
        @RequestBody RegisterRequstDTO req) {

        RegisterresponseDTO res = authService.register(req);
        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }

        //email service
         // Enhance the response with more meaningful data
         Map<String, Object> response = new HashMap<>();
         response.put("status", "success");
         response.put("message", res.getMessage());
         response.put("userInfo", Map.of(
             "username", res.getUsername(),
             "email", res.getEmail(),
             "role", res.getRole()
         ));


        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO loginData,
            HttpServletResponse response) {
        LoginResponseDTO res = authService.login(loginData);
        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }

        Cookie jwtCookie = new Cookie("jwt", res.getToken());
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(60 * 60);
        jwtCookie.setDomain("localhost");

        response.addCookie(jwtCookie);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    //email service
    @GetMapping("/welcome")
    public ResponseEntity<?> welcomeUser(HttpServletRequest request) {
        String jwtToken = jwtService.extractJwtFromCookie(request);
        if (jwtToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authentication required."));
        }
        
        String username = jwtService.getusername(jwtToken);
        String email = (String) jwtService.getFieldFromToken(jwtToken, "email");
        String role = (String) jwtService.getFieldFromToken(jwtToken, "role");
        
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token."));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("greeting", "Welcome back, " + username + "!");
        response.put("userInfo", Map.of(
            "username", username,
            "email", email,
            "role", role
        ));
        
        // Add role-specific messages
        if ("Admin".equalsIgnoreCase(role)) {
            response.put("adminPanel", "/admin/dashboard");
            response.put("adminMessage", "You have administrator privileges.");
        } else {
            response.put("subscriptions", "/api/subscriptions");
            response.put("userMessage", "Explore our subscription services.");
        }
        
        return ResponseEntity.ok(response);
    }

    // getUserById
    @GetMapping("find-user/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        try {
            UserEntity user = authService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    

    // update user
    @PutMapping("update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody RegisterRequstDTO updatedUser) {
        try {
            UserEntity user = authService.updateUser(id, updatedUser);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    

    // delete user
    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        authService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    // Get all users (Admin only)
    @GetMapping("/get-all-users")
    public ResponseEntity<?> getAllUsers(HttpServletRequest request) {
        String token = jwtService.extractJwtFromCookie(request); // Extract JWT from cookies
        String userRole = jwtService.getUserRole(token); // Retrieve user role

        if ("ADMIN".equalsIgnoreCase(userRole)) {
            return ResponseEntity.ok(authService.getAllUsers());
        } else {
            return ResponseEntity.status(403).body("Unauthorized: Only admins can view all users");
        }
    }

}
