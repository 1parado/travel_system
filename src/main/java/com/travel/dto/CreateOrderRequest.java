package com.travel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {
    @NotBlank
    private String type;
    private Long flightId;
    private Long roomId;
    private Integer nights;
    private Long ticketId;
    private Integer quantity;
    private Long carId;
    private Integer days;
    private Long restaurantId;
    private Integer people;
}
