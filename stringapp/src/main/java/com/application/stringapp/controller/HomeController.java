package com.application.stringapp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.application.stringapp.service.JWTService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
public class HomeController {

    private final JWTService jwtService;

    public HomeController(JWTService jwtService){
        this.jwtService=jwtService;
    }

    @GetMapping
    public String getHello(){
        return "Hii";
    }

    @PostMapping("/login")
    public String login() {

        return jwtService.getJWTToken();
    }
    
    @GetMapping("/username")
    public String getUsername(@RequestParam String token) {
        return jwtService.getusername(token);
    }
    
}
