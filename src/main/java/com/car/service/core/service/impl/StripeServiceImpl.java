package com.car.service.core.service.impl;

import com.car.service.core.exception.StripeSessionException;
import com.car.service.core.model.StripePaymentStatus;
import com.car.service.core.service.StripeService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StripeServiceImpl implements StripeService {
    private static final long QUANTITY = 1;
    private static final int PRICE_MULTIPLIER = 100;

    public StripeServiceImpl(@Value("${stripe.api.key}") String apiKey) {
        Stripe.apiKey = apiKey;
    }

    @Override
    public Session createSession(SessionCreateParams sessionCreateParams) {
        try {
            return Session.create(sessionCreateParams);
        } catch (StripeException e) {
            throw new StripeSessionException(
                    "Exception occurred while creating session. " + e.getMessage());
        }
    }

    @Override
    public Boolean isSessionPayed(String sessionId) {
        try {
            return Session.retrieve(sessionId)
                    .getPaymentStatus()
                    .equals(StripePaymentStatus.PAID.getValue());
        } catch (StripeException e) {
            throw new StripeSessionException(
                    "Exception occurred while requesting payment status. " + e.getMessage());
        }
    }

    public SessionCreateParams getSessionParams(String productName, String currency,
                                                BigDecimal price, String successUrl,
                                                String cancelUrl) {

        return SessionCreateParams.builder()
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency(currency)
                                .setProductData(
                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                .setName(productName)
                                                .build())
                                .setUnitAmountDecimal(
                                        price.multiply(new BigDecimal(PRICE_MULTIPLIER)))
                                .build())
                        .setQuantity(QUANTITY)
                        .build())
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .build();
    }
}
