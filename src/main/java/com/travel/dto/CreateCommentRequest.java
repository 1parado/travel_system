package com.travel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class CreateCommentRequest {
    @NotBlank
    private String type;
    @NotNull
    private Long targetId;
    @Min(1) @Max(5)
    private Integer rating;
    @NotBlank
    private String content;
}