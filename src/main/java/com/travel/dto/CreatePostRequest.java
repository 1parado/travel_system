package com.travel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePostRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String content;
    private String images;
    private String tags;
    private String city;
}