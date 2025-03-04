package com.application.stringapp.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.application.stringapp.entity.Role;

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

    // getall users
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

    // create user
    public UserEntity createUser(RegisterRequstDTO userData) {
        UserEntity newUser = new UserEntity(
                userData.getName(),
                userData.getEmail(),
                userData.getUsername(),
                passwordEncoder.encode(userData.getPassword()),
                Role.USER);
        return userRepository.save(newUser);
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

    // register
    public RegisterresponseDTO register(RegisterRequstDTO req) {
        if (isUserEnable(req.getUsername())) {
            return new RegisterresponseDTO(null, "user already axist in the system", null, null, null);
        }
        UserEntity userData = this.createUser(req);
        if (userData.getId() == null) {
            return new RegisterresponseDTO(null, "system error", null, null, null);
        }
        return new RegisterresponseDTO(
                "User registered Successfully ",
                null,
                userData.getUsername(),
                userData.getEmail(),
                userData.getRole());
    }

    private Boolean isUserEnable(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}
