package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.entity.MembershipLevel;
import com.travel.entity.UserMembership;
import com.travel.entity.PointsTx;
import com.travel.mapper.MembershipLevelMapper;
import com.travel.mapper.UserMembershipMapper;
import com.travel.mapper.PointsTxMapper;
import com.travel.service.MembershipService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipServiceImpl implements MembershipService {
    private final MembershipLevelMapper levelMapper;
    private final UserMembershipMapper userMembershipMapper;
    private final PointsTxMapper pointsTxMapper;

    public MembershipServiceImpl(MembershipLevelMapper levelMapper, UserMembershipMapper userMembershipMapper, PointsTxMapper pointsTxMapper) {
        this.levelMapper = levelMapper;
        this.userMembershipMapper = userMembershipMapper;
        this.pointsTxMapper = pointsTxMapper;
    }

    @Override
    public List<MembershipLevel> levels() {
        return levelMapper.selectList(null);
    }

    @Override
    public UserMembership getOrInit(Long userId) {
        UserMembership um = userMembershipMapper.selectOne(new LambdaQueryWrapper<UserMembership>().eq(UserMembership::getUserId, userId));
        if (um != null) return um;
        MembershipLevel base = levelMapper.selectList(null).stream().sorted((a,b)->Integer.compare(a.getMinPoints(), b.getMinPoints())).findFirst().orElse(null);
        UserMembership n = new UserMembership();
        n.setUserId(userId);
        n.setLevelId(base == null ? null : base.getId());
        n.setPoints(0);
        n.setCreatedAt(LocalDateTime.now());
        n.setUpdatedAt(LocalDateTime.now());
        userMembershipMapper.insert(n);
        return n;
    }

    @Override
    public void addPoints(Long userId, int points, String reason, Long orderId) {
        UserMembership um = getOrInit(userId);
        um.setPoints(um.getPoints() + points);
        um.setUpdatedAt(LocalDateTime.now());
        userMembershipMapper.updateById(um);

        PointsTx tx = new PointsTx();
        tx.setUserId(userId);
        tx.setChangeAmount(points);
        tx.setReason(reason);
        tx.setOrderId(orderId);
        tx.setCreatedAt(LocalDateTime.now());
        pointsTxMapper.insert(tx);

        List<MembershipLevel> levels = levelMapper.selectList(null);
        levels.sort((a,b)->Integer.compare(b.getMinPoints(), a.getMinPoints()));
        for (MembershipLevel lv : levels) {
            if (um.getPoints() >= lv.getMinPoints()) { um.setLevelId(lv.getId()); break; }
        }
        um.setUpdatedAt(LocalDateTime.now());
        userMembershipMapper.updateById(um);
    }
}