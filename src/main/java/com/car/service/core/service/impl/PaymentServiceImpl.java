package com.car.service.core.service.impl;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.exception.AuthorizationException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.ExceptionMessages;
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
import com.car.service.core.util.PaymentUtil;
import com.car.service.core.util.StripeSessionUtil;
import com.car.service.core.util.UserUtil;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final UserUtil userUtil;
    private final RentalRepository rentalRepository;
    private final StripeService stripeService;
    private final StripeSessionUtil sesionUtil;
    private final PaymentMapper paymentMapper;
    private final NotificationService notificationService;
    private final NotificationMessageFactory notificationMessageFactory;
    private final PaymentUtil paymentUtil;

    @Override
    public PaymentDto createPayment(Authentication authentication, CreatePaymentDto requestDto) {
        User user = userUtil.getUserOrThrow(authentication);
        Rental rental = rentalRepository
                .findRentalByIdAndUserId(requestDto.getRentalId(), user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(ExceptionMessages.RENTAL_NOT_FOUND_BY_ID,
                                requestDto.getRentalId())));

        if (rental.getActualReturnDate() == null) {
            throw new InvalidEntityStateException(
                    String.format(ExceptionMessages.PAYMENT_CANNOT_BE_CREATED_RENTAL_ACTIVE,
                            rental.getId()));
        }

        String paymentName = paymentUtil.getPaymentName(rental.getCar());
        BigDecimal totalAmount = paymentUtil.calculatePaymentAmount(rental);
        SessionCreateParams sessionParams = sesionUtil.getSessionParams(paymentName,
                SessionCreateParams.PaymentMethodOptions.AcssDebit.Currency.USD.getValue(),
                totalAmount, paymentUtil.getSuccessUri(), paymentUtil.getCancelUri());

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
                throw new AuthorizationException(
                        String.format(ExceptionMessages.USER_NO_PERMISSION_VIEW_PAYMENTS,
                                user.getId()));
            }

            return paymentRepository
                    .findByOptionalUserId(user.getId(), pageable)
                    .map(paymentMapper::toDto);
        }

        return new PageImpl<>(paymentRepository
                .findByOptionalUserId(userId, pageable)
                .stream()
                .map(paymentMapper::toDto)
                .toList());
    }

    @Override
    public String handleSucceedPayment(String sessionId) {
        Payment payment = paymentRepository
                .findPaymentBySessionId(sessionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(ExceptionMessages.PAYMENT_NOT_FOUND_BY_SESSION_ID,
                                sessionId)));
        Boolean isSessionPayed = stripeService.isSessionPayed(sessionId);

        if (!isSessionPayed) {
            throw new InvalidEntityStateException(
                    String.format(ExceptionMessages.PAYMENT_SESSION_NOT_PAID, sessionId));
        }

        if (!payment
                .getStatus()
                .equals(PaymentStatus.PAYED)) {
            payment.setStatus(PaymentStatus.PAYED);
            paymentRepository.save(payment);
            notificationService.sendNotification(
                    notificationMessageFactory.buildSuccessfulPaymentMessage(payment));
        }

        return PaymentUtil.SUCCESSFUL_PAYMENT_PAGE_CONTENT;
    }

    @Override
    public String handleCanceledPayment(String sessionId) {
        Payment payment = paymentRepository
                .findPaymentBySessionId(sessionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(ExceptionMessages.PAYMENT_NOT_FOUND_BY_SESSION_ID,
                                sessionId)));
        if (payment
                .getStatus()
                .equals(PaymentStatus.PAYED)) {
            return PaymentUtil.ALREADY_PAYED_PAGE_CONTENT;
        }

        notificationService.sendNotification(
                notificationMessageFactory.buildCancelPaymentMessage(payment));
        return PaymentUtil.CANCELED_PAYMENT_PAGE_CONTENT;
    }
}
