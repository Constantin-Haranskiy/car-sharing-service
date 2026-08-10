package com.car.service.core.service;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface PaymentService {
    PaymentDto createPayment(Authentication authentication, CreatePaymentDto createPaymentDto);

    Page<PaymentDto> getPayments(Authentication authentication, Long userId, Pageable pageable);

    String handleSucceedPayment(String sessionId);

    String handleCanceledPayment(String sessionId);
}
