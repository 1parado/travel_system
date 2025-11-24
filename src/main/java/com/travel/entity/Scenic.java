package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("scenic")
public class Scenic {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private String name;
    private String city;
    private String description;
    private String openTime;
    private Double latitude;
    private Double longitude;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}

