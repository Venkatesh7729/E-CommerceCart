package com.ecommerce.service;

import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    @Override
    public User create(UserRequest request) {

        return repository.save(
                User.builder()
                        .name(request.getName())
                        .email(request.getEmail())
                        .build());
    }

    @Override
    public User get(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    @Override
    public List<User> getAll() {
        return repository.findAll();
    }
}