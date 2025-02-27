package com.application.stringapp.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.repository.UserRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
    
        UserEntity userData=userRepository.findByUsername(username).orElse(null);

        if(userData==null)throw new UsernameNotFoundException("user not found");
        UserDetails user= User.builder()
                .username(userData.getUsername())
                .password(userData.getPassword())
                .build();
        return user;
    }
}