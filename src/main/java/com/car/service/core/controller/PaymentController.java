package com.car.service.core.controller;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payment management", description = "Endpoints for managing payments")
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get payment", description = "Get payment")
    public Page<PaymentDto> getPayments(Authentication authentication,
                                        @RequestParam(value = "user_id", required = false)
                                        Long userId, Pageable pageable) {
        return paymentService.getPayments(authentication, userId, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Create payment session", description = "Create payment session")
    public PaymentDto createPaymentSession(HttpServletRequest request,
                                           Authentication authentication,
                                           @RequestBody @Valid CreatePaymentDto createPaymentDto) {
        return paymentService.createPayment(authentication, createPaymentDto);
    }

    @GetMapping("/success/{sessionId}")
    @Operation(summary = "Succeed payment endpoint", description = "Auto redirect endpoint for "
            + "succeed payments")
    public String succeedPayment(@PathVariable("sessionId") String sessionId) {
        return paymentService.handleSucceedPayment(sessionId);
    }

    @GetMapping("/cancel/{sessionId}")
    @Operation(summary = "Cancel payment endpoint", description = "Auto redirect endpoint for "
            + "canceled payments")
    public String canceledPayment(@PathVariable("sessionId") String sessionId) {
        return paymentService.handleCanceledPayment(sessionId);
    }
}
