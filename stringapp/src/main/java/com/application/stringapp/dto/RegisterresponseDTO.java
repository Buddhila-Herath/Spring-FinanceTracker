package com.application.stringapp.dto;

import com.application.stringapp.entity.Role;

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
    private Role role;


    public String getMessage() { return message; }
    public String getError() { return error; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
}
