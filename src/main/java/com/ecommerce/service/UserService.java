package com.ecommerce.service;

import com.ecommerce.dto.request.UserRequest;
import com.ecommerce.entity.User;

import java.util.List;

public interface UserService {

    User create(UserRequest request);

    User get(Long id);

    List<User> getAll();
}