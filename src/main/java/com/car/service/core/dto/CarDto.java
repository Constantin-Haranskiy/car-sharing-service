package com.car.service.core.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarDto {
    private Long id;
    private String model;
    private int inventory;
    private BigDecimal dailyFee;
}
