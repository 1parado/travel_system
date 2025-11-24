package com.travel.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String username;
    private String phone;
    private String email;
    private String role;
}

