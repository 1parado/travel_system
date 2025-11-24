package com.travel.service;

import com.travel.entity.MembershipLevel;
import com.travel.entity.UserMembership;

import java.util.List;

public interface MembershipService {
    List<MembershipLevel> levels();
    UserMembership getOrInit(Long userId);
    void addPoints(Long userId, int points, String reason, Long orderId);
}