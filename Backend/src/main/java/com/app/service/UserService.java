package com.app.service;

import com.app.entity.User;
import com.app.request.LoginRequest;
import com.app.response.Response;

public interface UserService {

    // ✅ Register user
    Response registerUser(User user);

    // ✅ Login user
    Response loginUser(LoginRequest loginRequest);
}
