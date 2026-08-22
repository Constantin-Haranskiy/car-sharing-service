package com.car.service.core.util;

import com.car.service.core.model.Payment;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

public class SessionDataFactory {
    private static final String SUCCESS_PAYMENT_URI = "success-url.com";
    private static final String CANCEL_PAYMENT_URI = "cancel-url.com";

    public static Session dummySession() {
        return new Session();
    }

    public static SessionCreateParams dummySessionParams() {
        return SessionCreateParams
                .builder()
                .build();
    }

    public static Session createSessionByPayment(Payment payment) {
        Session session = new Session();
        session.setUrl(payment.getSessionUrl());
        session.setId(payment.getSessionId());
        session.setSuccessUrl(SUCCESS_PAYMENT_URI);
        session.setSuccessUrl(CANCEL_PAYMENT_URI);
        session.setAmountTotal(payment
                .getAmountToPay()
                .longValue() * 100);
        return session;
    }
}