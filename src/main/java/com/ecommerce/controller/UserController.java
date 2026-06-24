package com.ecommerce.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.entity.User;
import com.ecommerce.service.UserService;

import lombok.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping
    public User create(
            @RequestBody UserRequest request) {

        return service.create(request);
    }

    @GetMapping
    public List<User> getAll() {

        return service.getAll();
    }

    @GetMapping("/{id}")
    public User get(
            @PathVariable Long id) {

        return service.get(id);
    }
}
