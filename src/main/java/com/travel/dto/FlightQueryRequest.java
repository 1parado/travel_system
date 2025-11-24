package com.travel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class FlightQueryRequest {
    @NotBlank
    private String from;
    @NotBlank
    private String to;
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
    private String date;
    private Integer page;
    private Integer size;
    private String sort; // departTime | price
    private String order; // asc | desc
}
