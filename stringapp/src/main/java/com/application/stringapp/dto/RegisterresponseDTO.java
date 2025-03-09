package com.application.stringapp.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class RegisterresponseDTO {

    private String message;
    private String error;
    private String username;
    private String email;
    private String role;

}
