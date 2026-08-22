package com.car.service.core.util;

import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class StripeSessionUtil {
    private static final long QUANTITY = 1;
    private static final int PRICE_MULTIPLIER = 100;

    public SessionCreateParams getSessionParams(String productName, String currency,
                                                BigDecimal price, String successUrl,
                                                String cancelUrl) {

        return SessionCreateParams
                .builder()
                .addLineItem(SessionCreateParams.LineItem
                        .builder()
                        .setPriceData(SessionCreateParams.LineItem.PriceData
                                .builder()
                                .setCurrency(currency)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData
                                        .builder()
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
