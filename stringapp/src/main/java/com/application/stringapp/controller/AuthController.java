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

import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @GetMapping
    public List<UserEntity> getAllUsers(){
        return authService.getAllUsers();
    }

    @PostMapping
    public UserEntity createUser(@RequestBody RegisterRequstDTO user){
        return authService.createUser(user);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginData) {
        LoginResponseDTO res = authService.login(loginData);

        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterresponseDTO> register(@RequestBody RegisterRequstDTO req) {
        RegisterresponseDTO res = authService.register(req);

        if (res.getError() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}
//     @PostMapping("/login")
//         public ResponseEntity<LoginRequestDTO> login(@RequestBody LoginRequestDTO loginData){

//         LoginRequestDTO res=authService.login(loginData);

//         if (res.getError() != null)return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);          
        
//         return ResponseEntity.status(HttpStatus.OK).body(res);
//         }
//         @PostMapping("/register")
//         public ResponseEntity<RegisterresponseDTO> register(@RequestBody RegisterRequstDTO req) {

//             RegisterresponseDTO res = authService.register(req);

//         if (res.getError() != null) {
//             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
//         }
//         return ResponseEntity.status(HttpStatus.OK).body(res);    }
// }

