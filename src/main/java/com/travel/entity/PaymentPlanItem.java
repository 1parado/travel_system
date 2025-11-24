package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("payment_plan_item")
public class PaymentPlanItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Integer seq;
    private java.time.LocalDateTime dueDate;
    private java.math.BigDecimal amount;
    private String status;
    private java.time.LocalDateTime paidAt;
}