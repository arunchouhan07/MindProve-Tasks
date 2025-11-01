package com.example.mindprove.controller;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @PostMapping
    public String createUser(@RequestBody UserDto user) {
        return "User created: " + user.getName();
    }

    @GetMapping("/{id}")
    public String getUser(@PathVariable Long id) {
        return "User id: " + id;
    }

    @Data
    static class UserDto {
        private String name;
        private String email;
    }
}

