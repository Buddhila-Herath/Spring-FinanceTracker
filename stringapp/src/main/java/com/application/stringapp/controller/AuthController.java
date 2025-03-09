package com.application.stringapp.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.application.stringapp.dto.LoginRequestDTO;
import com.application.stringapp.dto.LoginResponseDTO;
import com.application.stringapp.dto.RegisterRequstDTO;
import com.application.stringapp.dto.RegisterresponseDTO;
import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.service.AuthService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // get all users

    // ✅ Only Admin can access all users
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public List<UserEntity> getAllUsers() {
        return authService.getAllUsers();
    }

    // getUserById
    @GetMapping("/{id}")
    public ResponseEntity<UserEntity> getUserById(@PathVariable String id) {
        UserEntity user = authService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // update user
    @PutMapping("/{id}")
    public ResponseEntity<UserEntity> updateUser(@PathVariable String id, @RequestBody RegisterRequstDTO updatedUser) {
        UserEntity user = authService.updateUser(id, updatedUser);
        return ResponseEntity.ok(user);
    }

    // delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        authService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterresponseDTO> register(@RequestBody RegisterRequstDTO req) {

        RegisterresponseDTO res = authService.register(req);
        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginData) {
        LoginResponseDTO res = authService.login(loginData);
        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}
