package com.university.event.controller;

import com.university.event.dto.ApiResponse;
import com.university.event.dto.LoginRequest;
import com.university.event.dto.LoginResponse;
import com.university.event.entity.User;
import com.university.event.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success("登录成功", response);
    }
    
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.success("退出成功", null);
    }
    
    @GetMapping("/info")
    public ApiResponse<User> getUserInfo(@RequestAttribute("username") String username) {
        User user = authService.getCurrentUser(username);
        user.setPassword(null);
        return ApiResponse.success(user);
    }
}
