package com.application.stringapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Data
@Getter
@Setter

public class LoginRequestDTO {
    private String username;
    private String password;



}
