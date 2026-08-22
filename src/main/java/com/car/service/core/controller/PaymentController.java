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
@Tag(name = "Payment management", description = "Endpoints for managing rental payments")
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get payments", description =
            "Returns a paginated list of payments. Customers see only their own "
                    + "payments, managers can filter by user id")
    public Page<PaymentDto> getPayments(Authentication authentication,
                                        @RequestParam(value = "user_id", required = false)
                                        Long userId, Pageable pageable) {
        return paymentService.getPayments(authentication, userId, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Create payment session", description = "Creates a Stripe checkout "
            + "session for a completed rental")
    public PaymentDto createPaymentSession(HttpServletRequest request,
                                           Authentication authentication,
                                           @RequestBody @Valid CreatePaymentDto createPaymentDto) {
        return paymentService.createPayment(authentication, createPaymentDto);
    }

    @GetMapping("/success/{sessionId}")
    @Operation(summary = "Handle successful payment", description = "Auto-redirect endpoint "
            + "invoked by Stripe after a successful payment")
    public String succeedPayment(@PathVariable("sessionId") String sessionId) {
        return paymentService.handleSucceedPayment(sessionId);
    }

    @GetMapping("/cancel/{sessionId}")
    @Operation(summary = "Handle canceled payment", description = "Auto-redirect endpoint invoked"
            + " by Stripe after a canceled payment")
    public String canceledPayment(@PathVariable("sessionId") String sessionId) {
        return paymentService.handleCanceledPayment(sessionId);
    }
}
