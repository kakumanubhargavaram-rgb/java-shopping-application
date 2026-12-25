package com.example.user_service.controller;


import com.example.user_service.dto.JwtResponse;
import com.example.user_service.dto.LoginRequest;
import com.example.user_service.dto.UserResponse;
import com.example.user_service.entity.User;
import com.example.user_service.service.UserService;
import com.example.user_service.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/auth")
public class AuthController {


    @Autowired
    private UserService userService;


    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private JwtUtil jwtUtil;



    @PostMapping("/register")
    public UserResponse register(@RequestBody User user) {

        User registeredUser = userService.saveUser(user);
        return new UserResponse(
                registeredUser.getId(),
                registeredUser.getUsername(),
                registeredUser.getEmail()
        );
    }



    @PostMapping("/login")
    public JwtResponse login(
            @RequestBody LoginRequest request
    ) {


        User user =
                userService.findByUsername(
                        request.getUsername()
                );


        if(!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {

            throw new RuntimeException(
                    "Invalid username or password"
            );
        }


        String token =
                jwtUtil.generateToken(
                        user.getUsername()
                );


        return new JwtResponse(token);
    }
}