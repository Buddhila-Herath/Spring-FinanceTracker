package com.application.stringapp.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
//email service

import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.application.stringapp.dto.LoginRequestDTO;
import com.application.stringapp.dto.LoginResponseDTO;
import com.application.stringapp.dto.RegisterRequstDTO;
import com.application.stringapp.dto.RegisterresponseDTO;
import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.repository.UserRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    //email service
    private final EmailService emailService;

    // Email Validation Pattern (must end with "@gmail.com")
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@gmail\\.com$");

    // register
    public RegisterresponseDTO register(RegisterRequstDTO req) {
        // Validate email format
        if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            return new RegisterresponseDTO(null, "Invalid email format. Must be a Gmail address (@gmail.com)", null,
                    null, null);
        }

        if (req.getName().length() < 4) {
            return new RegisterresponseDTO(null, "UserName must be greater than 4 characters", null, null, null);
        }
        if (req.getUsername().isEmpty()) {
            return new RegisterresponseDTO(null, "UserName is required", null, null, null);
        }

        // Validate password length
        if (req.getPassword().length() < 5) {
            return new RegisterresponseDTO(null, "Password must be at least 5 characters long", null, null, null);
        }

        if (isUserEnable(req.getUsername())) {
            return new RegisterresponseDTO(null, "user already exist in the system", null, null, null);
        }
        
        UserEntity userData = this.createUser(req);
        if (userData.getId() == null) {
            return new RegisterresponseDTO(null, "system error", null, null, null);
        }

        //email service
        try {
            emailService.sendWelcomeEmail(userData.getEmail(), userData.getName(), userData.getUsername());
            System.out.println("Welcome email sent to: " + userData.getEmail());
        } catch (Exception e) {
            System.out.println("Failed to send welcome email: " + e.getMessage());
            // Continue with registration even if email fails
        }


        return new RegisterresponseDTO(
                "User registered Successfully ",
                null,
                userData.getUsername(),
                userData.getEmail(),
                userData.getRole());
    }

    // login
    public LoginResponseDTO login(LoginRequestDTO loginData) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginData.getUsername(), loginData.getPassword()));
        } catch (Exception e) {
            return new LoginResponseDTO(null, null, "Invalid username or password", "error");
        }

        // Fetch user from the database
        UserEntity user = userRepository.findByUsername(loginData.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole()); // Get role dynamically
        claims.put("email", user.getEmail()); // Get email dynamically

        String token = jwtService.getJWTToken(loginData.getUsername(), claims);

        System.out.println(jwtService.getFieldFromToken(token, "role"));

        return new LoginResponseDTO(token, LocalDateTime.now(), null, "Token generated successfully");
    }

    // create user
    public UserEntity createUser(RegisterRequstDTO userData) {
        UserEntity users = new UserEntity();

        if (userData.getRole() == null || userData.getRole().isEmpty()) {
            userData.setRole("User");
        }
        users.setEmail(userData.getEmail());
        users.setName(userData.getName());
        users.setUsername(userData.getUsername());
        users.setPassword(passwordEncoder.encode(userData.getPassword()));
        users.setRole(userData.getRole());
        return userRepository.save(users);
    }

    // Retrieve all users from the database (Admin only)
    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    // get user by id
    public UserEntity getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // update user
    public UserEntity updateUser(String id, RegisterRequstDTO updatedUser) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate email format
        if (!EMAIL_PATTERN.matcher(updatedUser.getEmail()).matches()) {
            throw new RuntimeException("Invalid email format. Must be a Gmail address (@gmail.com)");
        }

        // Validate password length
        if (updatedUser.getPassword().length() < 5) {
            throw new RuntimeException("Password must be at least 5 characters long");
        }

        if (updatedUser.getName().length() < 1) {
            throw new RuntimeException("User name is required");
        }
        if (updatedUser.getUsername().length() < 4) {
            throw new RuntimeException("Username must be at least 4 characters long");
        }

        user.setName(updatedUser.getName());
        user.setEmail(updatedUser.getEmail());
        user.setUsername(updatedUser.getUsername());
        user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));

        return userRepository.save(user);
    }

    // delete user
    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }

    private Boolean isUserEnable(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}
