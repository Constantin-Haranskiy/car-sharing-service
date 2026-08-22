package com.car.service.core.service;

import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

public interface StripeService {
    Session createSession(SessionCreateParams sessionCreateParams);

    Boolean isSessionPayed(String sessionId);
}
