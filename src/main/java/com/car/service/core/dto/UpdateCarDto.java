package com.car.service.core.dto;

import com.car.service.core.model.CarType;
import com.car.service.core.validation.NotBlankOrNull;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCarDto {
    @NotBlankOrNull
    private String model;
    @NotBlankOrNull
    private String brand;
    private CarType type;

    @Min(0)
    private Integer inventory;

    @Min(1)
    private BigDecimal dailyFee;
}
