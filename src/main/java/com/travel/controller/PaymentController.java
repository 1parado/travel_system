package com.travel.controller;

import com.travel.entity.Payment;
import com.travel.entity.PaymentPlan;
import com.travel.service.PaymentService;
import com.travel.utils.Result;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) { this.paymentService = paymentService; }

    @PostMapping("/create")
    public Result<Payment> create(@RequestBody CreatePaymentRequest req) {
        Payment p = paymentService.createPayment(currentUserId(), req.orderIds, req.method);
        return Result.ok(p);
    }

    @PostMapping("/{id}/pay")
    public Result<Payment> pay(@PathVariable("id") Long id) {
        Payment p = paymentService.pay(id, currentUserId());
        return Result.ok(p);
    }

    @GetMapping("/{id}")
    public Result<Payment> get(@PathVariable("id") Long id) { return Result.ok(paymentService.get(id)); }

    @GetMapping("/{id}/orders")
    public Result<java.util.List<com.travel.entity.OrderMain>> orders(@PathVariable("id") Long id) { return Result.ok(paymentService.orders(id)); }

    @PostMapping("/{id}/installment")
    public Result<PaymentPlan> createPlan(@PathVariable("id") Long id, @RequestBody CreatePlanRequest req) {
        PaymentPlan plan = paymentService.createInstallmentPlan(id, req.terms, req.intervalDays);
        return Result.ok(plan);
    }

    @GetMapping("/plan/{id}/items")
    public Result<java.util.List<com.travel.entity.PaymentPlanItem>> planItems(@PathVariable("id") Long id) { return Result.ok(paymentService.listPlanItems(id)); }

    @GetMapping("/{id}/plan")
    public Result<com.travel.entity.PaymentPlan> getPlan(@PathVariable("id") Long id) { return Result.ok(paymentService.getPlan(id)); }

    @PostMapping("/plan/{id}/pay")
    public Result<String> payNext(@PathVariable("id") Long id) {
        paymentService.payNextInstallment(id, currentUserId());
        return Result.ok("OK");
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }

    public static class CreatePaymentRequest {
        @NotEmpty
        public List<Long> orderIds;
        @NotNull
        public String method;
    }

    public static class CreatePlanRequest {
        @NotNull
        public Integer terms;
        @NotNull
        public Integer intervalDays;
    }
}