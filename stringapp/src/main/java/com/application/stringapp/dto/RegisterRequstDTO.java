package com.application.stringapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@AllArgsConstructor
@Getter
@Setter
public class RegisterRequstDTO {
    private String name;
    private String email;
    private String username;
    private String password;
    private String role;

}


