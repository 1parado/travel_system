package com.travel.controller;

import com.travel.entity.MembershipLevel;
import com.travel.entity.UserMembership;
import com.travel.service.MembershipService;
import com.travel.utils.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membership")
public class MembershipController {
    private final MembershipService membershipService;
    public MembershipController(MembershipService membershipService) { this.membershipService = membershipService; }

    @GetMapping("/levels")
    public Result<List<MembershipLevel>> levels() { return Result.ok(membershipService.levels()); }

    @GetMapping("/me")
    public Result<UserMembership> me() { return Result.ok(membershipService.getOrInit(currentUserId())); }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}