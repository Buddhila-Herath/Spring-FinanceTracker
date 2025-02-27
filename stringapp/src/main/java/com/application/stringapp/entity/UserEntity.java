package com.application.stringapp.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor  // ✅ Add this to fix potential issues
@Data
@Document(collection = "user")
public class UserEntity {

    
 
    @Id
    private String id;
    private String name;
    private String email;
    @Indexed(unique = true)
    private String username;
    private String password;



     // ✅ Custom Constructor without 'id' for creating new users
     public UserEntity(String name, String email, String username, String password) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
    }

}
