package com.application.stringapp.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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

    public List<UserEntity> getAllUsers(){
        return userRepository.findAll();
    }

    public UserEntity createUser(RegisterRequstDTO userData){
        UserEntity newUser=new UserEntity(userData.getName(),
                userData.getEmail(),
                userData.getUsername(),
                passwordEncoder.encode(userData.getPassword()));
        return userRepository.save(newUser);
    }

    public LoginResponseDTO login(LoginRequestDTO loginData){
        //Boolean userPresent = isUserEnable(loginData.getUsername());
        // if(!userPresent) return new LoginResponseDTO(null, null, "UserNot found", "error");
    
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginData.getUsername(),loginData.getPassword()));

        } catch (Exception e) {
            return new LoginResponseDTO(null,null,"user not found","error");
        }

        Map<String,Object> claims = new HashMap<String,Object>();
        claims.put("role","User");
        claims.put("email","Company@gmail.com");

        String token= jwtService.getJWTToken(loginData.getUsername(), claims);
 
        System.out.println(jwtService.getFieldFromToken(token, "role"));
        return new LoginResponseDTO(token, LocalDateTime.now(), null, "token generate trouble");

    }

    public RegisterresponseDTO register(RegisterRequstDTO req){
        if(isUserEnable(req.getUsername())) return new RegisterresponseDTO(null,"user already axist in the system");
       
        var userData = this.createUser(req);
        if(userData.getId()==null) return new RegisterresponseDTO(null,"system error");
        return new RegisterresponseDTO(String.format("User registered at %S ", userData.getId()),null);
    }

    private Boolean isUserEnable(String username){
        return userRepository.findByUsername(username).isPresent();
    }
}
