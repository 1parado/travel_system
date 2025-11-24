package com.travel.controller;

import com.travel.dto.LoginRequest;
import com.travel.dto.RegisterRequest;
import com.travel.entity.User;
import com.travel.security.JwtUtil;
import com.travel.service.UserService;
import com.travel.utils.Result;
import com.travel.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest req) {
        User u = userService.register(req.getUsername(), req.getPassword(), req.getPhone(), req.getEmail());
        String token = jwtUtil.generate(u.getUsername(), Map.of("role", u.getRole(), "uid", u.getId()));
        
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(u.getId());
        userInfo.setUsername(u.getUsername());
        userInfo.setEmail(u.getEmail());
        userInfo.setPhone(u.getPhone());
        userInfo.setRole(u.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userInfo);
        
        return Result.ok(data);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        User u = userService.findByUsername(req.getUsername());
        if (u == null || !userService.checkPassword(u, req.getPassword())) {
            return Result.fail(401, "用户名或密码错误");
        }
        String token = jwtUtil.generate(u.getUsername(), Map.of("role", u.getRole(), "uid", u.getId()));
        
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(u.getId());
        userInfo.setUsername(u.getUsername());
        userInfo.setEmail(u.getEmail());
        userInfo.setPhone(u.getPhone());
        userInfo.setRole(u.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userInfo);
        
        return Result.ok(data);
    }
}