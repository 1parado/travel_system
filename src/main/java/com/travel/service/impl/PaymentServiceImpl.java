package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.entity.OrderMain;
import com.travel.entity.Payment;
import com.travel.entity.PaymentOrder;
import com.travel.entity.PaymentPlan;
import com.travel.entity.PaymentPlanItem;
import com.travel.entity.MembershipLevel;
import com.travel.entity.UserMembership;
import com.travel.mapper.OrderMainMapper;
import com.travel.mapper.PaymentMapper;
import com.travel.mapper.PaymentOrderMapper;
import com.travel.mapper.PaymentPlanMapper;
import com.travel.mapper.PaymentPlanItemMapper;
import com.travel.mapper.MembershipLevelMapper;
import com.travel.mapper.UserMembershipMapper;
import com.travel.service.MembershipService;
import com.travel.service.OrderService;
import com.travel.service.PaymentService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final OrderMainMapper orderMainMapper;
    private final PaymentMapper paymentMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentPlanMapper paymentPlanMapper;
    private final PaymentPlanItemMapper paymentPlanItemMapper;
    private final MembershipService membershipService;
    private final MembershipLevelMapper levelMapper;
    private final UserMembershipMapper userMembershipMapper;
    private final OrderService orderService;

    public PaymentServiceImpl(OrderMainMapper orderMainMapper, PaymentMapper paymentMapper, PaymentOrderMapper paymentOrderMapper, PaymentPlanMapper paymentPlanMapper, PaymentPlanItemMapper paymentPlanItemMapper, MembershipService membershipService, MembershipLevelMapper levelMapper, UserMembershipMapper userMembershipMapper, OrderService orderService) {
        this.orderMainMapper = orderMainMapper;
        this.paymentMapper = paymentMapper;
        this.paymentOrderMapper = paymentOrderMapper;
        this.paymentPlanMapper = paymentPlanMapper;
        this.paymentPlanItemMapper = paymentPlanItemMapper;
        this.membershipService = membershipService;
        this.levelMapper = levelMapper;
        this.userMembershipMapper = userMembershipMapper;
        this.orderService = orderService;
    }

    @Override
    public Payment createPayment(Long userId, List<Long> orderIds, String method) {
        List<OrderMain> orders = new ArrayList<>();
        BigDecimal amount = BigDecimal.ZERO;
        for (Long oid : orderIds) {
            OrderMain o = orderMainMapper.selectById(oid);
            if (o == null || !o.getUserId().equals(userId) || !"UNPAID".equals(o.getStatus())) continue;
            orders.add(o);
            amount = amount.add(o.getTotalPrice());
        }
        UserMembership um = membershipService.getOrInit(userId);
        MembershipLevel lv = um.getLevelId() == null ? null : levelMapper.selectById(um.getLevelId());
        BigDecimal rate = lv == null ? BigDecimal.ZERO : lv.getDiscountRate();
        BigDecimal discount = amount.multiply(rate);
        BigDecimal finalAmount = amount.subtract(discount).setScale(2, java.math.RoundingMode.HALF_UP);
        Payment p = new Payment();
        p.setUserId(userId);
        p.setAmount(amount);
        p.setDiscount(discount);
        p.setFinalAmount(finalAmount);
        p.setMethod(method);
        p.setStatus("PENDING");
        p.setCreatedAt(LocalDateTime.now());
        p.setUpdatedAt(LocalDateTime.now());
        paymentMapper.insert(p);
        for (OrderMain o : orders) {
            PaymentOrder po = new PaymentOrder();
            po.setPaymentId(p.getId());
            po.setOrderId(o.getId());
            paymentOrderMapper.insert(po);
        }
        return p;
    }

    @Override
    public Payment pay(Long paymentId, Long userId) {
        Payment p = paymentMapper.selectById(paymentId);
        if (p == null || !p.getUserId().equals(userId)) throw new IllegalArgumentException("支付不存在");
        if (!"PENDING".equals(p.getStatus())) return p;
        List<PaymentOrder> links = paymentOrderMapper.selectList(new LambdaQueryWrapper<PaymentOrder>().eq(PaymentOrder::getPaymentId, paymentId));
        for (PaymentOrder link : links) {
            orderService.pay(link.getOrderId(), userId);
        }
        p.setStatus("PAID");
        p.setUpdatedAt(LocalDateTime.now());
        paymentMapper.updateById(p);
        membershipService.addPoints(userId, p.getFinalAmount().setScale(0, java.math.RoundingMode.DOWN).intValue(), "支付积分", links.isEmpty() ? null : links.get(0).getOrderId());
        return p;
    }

    @Override
    public PaymentPlan createInstallmentPlan(Long paymentId, int terms, int intervalDays) {
        Payment p = paymentMapper.selectById(paymentId);
        if (p == null || !"PENDING".equals(p.getStatus())) throw new IllegalArgumentException("支付不存在");
        PaymentPlan plan = new PaymentPlan();
        plan.setPaymentId(paymentId);
        plan.setTerms(terms);
        plan.setStatus("ACTIVE");
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        paymentPlanMapper.insert(plan);
        java.math.BigDecimal base = p.getFinalAmount().divide(new BigDecimal(terms), 2, java.math.RoundingMode.DOWN);
        java.math.BigDecimal acc = BigDecimal.ZERO;
        for (int i=1;i<=terms;i++) {
            java.math.BigDecimal amt = (i==terms) ? p.getFinalAmount().subtract(acc) : base;
            PaymentPlanItem item = new PaymentPlanItem();
            item.setPlanId(plan.getId());
            item.setSeq(i);
            item.setDueDate(LocalDateTime.now().plusDays((long)intervalDays*i));
            item.setAmount(amt);
            item.setStatus("UNPAID");
            paymentPlanItemMapper.insert(item);
            acc = acc.add(amt);
        }
        return plan;
    }

    @Override
    public void payNextInstallment(Long planId, Long userId) {
        PaymentPlan plan = paymentPlanMapper.selectById(planId);
        if (plan == null || !"ACTIVE".equals(plan.getStatus())) throw new IllegalArgumentException("分期不存在");
        List<PaymentPlanItem> items = paymentPlanItemMapper.selectList(new LambdaQueryWrapper<PaymentPlanItem>().eq(PaymentPlanItem::getPlanId, planId).orderByAsc(PaymentPlanItem::getSeq));
        for (PaymentPlanItem item : items) {
            if ("UNPAID".equals(item.getStatus())) {
                item.setStatus("PAID");
                item.setPaidAt(LocalDateTime.now());
                paymentPlanItemMapper.updateById(item);
                Payment p = paymentMapper.selectById(plan.getPaymentId());
                membershipService.addPoints(userId, item.getAmount().setScale(0, java.math.RoundingMode.DOWN).intValue(), "分期支付积分", null);
                boolean allPaid = items.stream().allMatch(it -> "PAID".equals(it.getStatus()) || it.getId().equals(item.getId()));
                if (allPaid) {
                    p.setStatus("PAID");
                    p.setUpdatedAt(LocalDateTime.now());
                    paymentMapper.updateById(p);
                    List<PaymentOrder> links = paymentOrderMapper.selectList(new LambdaQueryWrapper<PaymentOrder>().eq(PaymentOrder::getPaymentId, p.getId()));
                    for (PaymentOrder link : links) { orderService.pay(link.getOrderId(), userId); }
                    plan.setStatus("PAID");
                    plan.setUpdatedAt(LocalDateTime.now());
                    paymentPlanMapper.updateById(plan);
                }
                return;
            }
        }
        throw new IllegalStateException("无未支付的分期");
    }

    @Override
    public Payment get(Long paymentId) {
        return paymentMapper.selectById(paymentId);
    }

    @Override
    public List<OrderMain> orders(Long paymentId) {
        List<PaymentOrder> links = paymentOrderMapper.selectList(new LambdaQueryWrapper<PaymentOrder>().eq(PaymentOrder::getPaymentId, paymentId));
        List<OrderMain> list = new java.util.ArrayList<>();
        for (PaymentOrder link : links) {
            OrderMain o = orderMainMapper.selectById(link.getOrderId());
            if (o != null) list.add(o);
        }
        return list;
    }

    @Override
    public List<PaymentPlanItem> listPlanItems(Long planId) {
        return paymentPlanItemMapper.selectList(new LambdaQueryWrapper<PaymentPlanItem>().eq(PaymentPlanItem::getPlanId, planId).orderByAsc(PaymentPlanItem::getSeq));
    }

    @Override
    public PaymentPlan getPlan(Long paymentId) {
        return paymentPlanMapper.selectOne(new LambdaQueryWrapper<PaymentPlan>()
                .eq(PaymentPlan::getPaymentId, paymentId)
                .orderByDesc(PaymentPlan::getCreatedAt)
                .last("limit 1"));
    }
}