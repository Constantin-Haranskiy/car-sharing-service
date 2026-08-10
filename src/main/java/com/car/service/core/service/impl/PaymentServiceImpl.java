package com.car.service.core.service.impl;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.exception.AuthorizationException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.InvalidEntityStateException;
import com.car.service.core.factory.NotificationMessageFactory;
import com.car.service.core.mapper.PaymentMapper;
import com.car.service.core.model.Payment;
import com.car.service.core.model.PaymentStatus;
import com.car.service.core.model.PaymentType;
import com.car.service.core.model.Rental;
import com.car.service.core.model.User;
import com.car.service.core.repository.PaymentRepository;
import com.car.service.core.repository.RentalRepository;
import com.car.service.core.service.NotificationService;
import com.car.service.core.service.PaymentService;
import com.car.service.core.service.StripeService;
import com.car.service.core.util.UserUtil;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private static final String SUCCESSFUL_PAYMENT_PAGE_CONTENT = "Payment succeeded";
    private static final String CANCELED_PAYMENT_PAGE_CONTENT =
            "Payment cancelled. Pay attention the payment session is available for only 24 hours";
    private static final String ALREADY_PAYED_PAGE_CONTENT = "Payment already paid successfully";

    private final PaymentRepository paymentRepository;
    private final UserUtil userUtil;
    private final RentalRepository rentalRepository;
    private final StripeService stripeService;
    private final PaymentMapper paymentMapper;
    private final NotificationService notificationService;
    private final NotificationMessageFactory notificationMessageFactory;

    @Value("${fine.multiplier}")
    private Double fineMultiplier;

    @Override
    public PaymentDto createPayment(Authentication authentication,
                                    CreatePaymentDto createPaymentDto) {
        User user = userUtil.getUserOrThrow(authentication);
        Rental rental = rentalRepository.findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                        user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Rental with id:" + createPaymentDto.getRentalId() + " not found"));
        if (rental.getActualReturnDate() == null) {
            throw new InvalidEntityStateException(
                    "Payment cannot be created because rental with id: " + rental.getId()
                            + " is still active");
        }

        String paymentName = "Rental car: " + rental.getCar()
                .getBrand() + " " + rental.getCar()
                .getModel();
        BigDecimal totalAmount = calculatePaymentAmount(rental);
        String baseUrl = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .replacePath(null)
                .build()
                .toUriString();

        SessionCreateParams sessionParams = stripeService.getSessionParams(paymentName,
                SessionCreateParams.PaymentMethodOptions.AcssDebit.Currency.USD.getValue(),
                totalAmount, baseUrl + "/payments/success/{CHECKOUT_SESSION_ID}",
                baseUrl + "/payments/cancel/{CHECKOUT_SESSION_ID}");

        Session session = stripeService.createSession(sessionParams);

        Payment payment = new Payment();
        payment.setRental(rental);
        payment.setType(rental.isRentOverdue() ? PaymentType.FINE : PaymentType.PAYMENT);
        payment.setAmountToPay(totalAmount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setSessionId(session.getId());
        payment.setSessionUrl(session.getUrl());

        return paymentMapper.toDto(paymentRepository.save(payment));
    }

    @Override
    public Page<PaymentDto> getPayments(Authentication authentication, Long userId,
                                        Pageable pageable) {
        User user = userUtil.getUserOrThrow(authentication);
        if (!user.isManager()) {
            if (userId != null && !userId.equals(user.getId())) {
                throw new AuthorizationException("User with id: " + user.getId()
                        + " does not have permission to view payments of other users");
            }

            return paymentRepository.findByOptionalUserId(user.getId(), pageable)
                    .map(paymentMapper::toDto);
        }

        return new PageImpl<>(paymentRepository.findByOptionalUserId(userId, pageable)
                .stream()
                .map(paymentMapper::toDto)
                .toList());
    }

    @Override
    public String handleSucceedPayment(String sessionId) {
        Payment payment = paymentRepository.findPaymentBySessionId(sessionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment with session id: " + sessionId + " not found"));
        Boolean isSessionPayed = stripeService.isSessionPayed(sessionId);

        if (!isSessionPayed) {
            throw new InvalidEntityStateException(
                    "Payment cannot be completed because Stripe session " + sessionId
                            + " has not been paid");
        }

        if (!payment.getStatus()
                .equals(PaymentStatus.PAYED)) {
            payment.setStatus(PaymentStatus.PAYED);
            paymentRepository.save(payment);
            notificationService.sendNotification(
                    notificationMessageFactory.buildSuccessfulPaymentMessage(payment));
        }

        return SUCCESSFUL_PAYMENT_PAGE_CONTENT;
    }

    @Override
    public String handleCanceledPayment(String sessionId) {
        Payment payment = paymentRepository.findPaymentBySessionId(sessionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment with session id: " + sessionId + " not found"));
        if (payment.getStatus()
                .equals(PaymentStatus.PAYED)) {
            return ALREADY_PAYED_PAGE_CONTENT;
        }

        notificationService.sendNotification(
                notificationMessageFactory.buildCancelPaymentMessage(payment));
        return CANCELED_PAYMENT_PAGE_CONTENT;
    }

    private BigDecimal calculatePaymentAmount(Rental rental) {
        long rentalDays = ChronoUnit.DAYS.between(rental.getRentalDate(), rental.getReturnDate());
        BigDecimal paymentAmount = rental.getCar()
                .getDailyFee()
                .multiply(BigDecimal.valueOf(rentalDays));
        if (rental.isRentOverdue()) {
            long overdueDays =
                    ChronoUnit.DAYS.between(rental.getReturnDate(), rental.getActualReturnDate());
            paymentAmount = paymentAmount.add(BigDecimal.valueOf(overdueDays * fineMultiplier)
                    .multiply(rental.getCar()
                            .getDailyFee()));
        }
        return paymentAmount;
    }
}
