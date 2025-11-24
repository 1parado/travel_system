package com.travel.service;

import com.travel.entity.User;

public interface UserService {
    User register(String username, String rawPassword, String phone, String email);
    User findByUsername(String username);
    boolean checkPassword(User user, String rawPassword);
    void updateProfile(User user);
}
