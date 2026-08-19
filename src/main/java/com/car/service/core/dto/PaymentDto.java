package com.car.service.core.dto;

import com.car.service.core.model.PaymentStatus;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class PaymentDto {
    private Long id;
    private PaymentStatus status;
    private Long rentalId;
    private String sessionUrl;
    private String sessionId;
    private BigDecimal amountToPay;
}
