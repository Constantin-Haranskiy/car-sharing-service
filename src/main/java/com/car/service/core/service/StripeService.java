package com.car.service.core.service;

import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;

public interface StripeService {
    Session createSession(SessionCreateParams sessionCreateParams);

    Boolean isSessionPayed(String sessionId);

    SessionCreateParams getSessionParams(String productName, String currency, BigDecimal price,
                                         String successUrl, String cancelUrl);
}
