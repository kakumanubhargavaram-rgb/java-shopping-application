package com.example.user_service.controller;

import com.example.user_service.entity.User;
import com.example.user_service.dto.UserResponse;
import com.example.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/users")
public class UserController {


    @Autowired
    private UserService userService;



    @PostMapping
    public UserResponse saveUser(@Valid @RequestBody User user) {

        return toUserResponse(userService.saveUser(user));
    }



    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers()
                .stream()
                .map(this::toUserResponse)
                .toList();
    }



    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {

        return toUserResponse(userService.getUserById(id));
    }



    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}