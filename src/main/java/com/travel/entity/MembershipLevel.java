package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("membership_level")
public class MembershipLevel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer minPoints;
    private java.math.BigDecimal discountRate;
    private String perks;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}