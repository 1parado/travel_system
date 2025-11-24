package com.travel.service;

import com.travel.entity.Payment;
import com.travel.entity.PaymentPlan;

import java.util.List;

public interface PaymentService {
    Payment createPayment(Long userId, List<Long> orderIds, String method);
    Payment pay(Long paymentId, Long userId);
    PaymentPlan createInstallmentPlan(Long paymentId, int terms, int intervalDays);
    void payNextInstallment(Long planId, Long userId);
    Payment get(Long paymentId);
    java.util.List<com.travel.entity.OrderMain> orders(Long paymentId);
    java.util.List<com.travel.entity.PaymentPlanItem> listPlanItems(Long planId);
    com.travel.entity.PaymentPlan getPlan(Long paymentId);
}