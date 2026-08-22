package com.car.service.core.service.impl;

import com.car.service.core.exception.ExceptionMessages;
import com.car.service.core.exception.StripeSessionException;
import com.car.service.core.model.StripePaymentStatus;
import com.car.service.core.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class StripeServiceImpl implements StripeService {
    @Override
    public Session createSession(SessionCreateParams sessionCreateParams) {
        try {
            return Session.create(sessionCreateParams);
        } catch (StripeException e) {
            throw new StripeSessionException(
                    String.format(ExceptionMessages.STRIPE_SESSION_CREATE_ERROR, e.getMessage()));
        }
    }

    @Override
    public Boolean isSessionPayed(String sessionId) {
        try {
            return Session
                    .retrieve(sessionId)
                    .getPaymentStatus()
                    .equals(StripePaymentStatus.PAID.getValue());
        } catch (StripeException e) {
            throw new StripeSessionException(
                    String.format(ExceptionMessages.STRIPE_PAYMENT_STATUS_ERROR, e.getMessage()));
        }
    }
}
