package com.car.service.core.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RentalRequestDto {
    @Positive
    private Long carId;
    @FutureOrPresent
    private LocalDate returnDate;
}
