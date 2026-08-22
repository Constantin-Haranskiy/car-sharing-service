package com.car.service.core.config;

import com.stripe.Stripe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {

    @Bean
    public String stripeApiKeyInitializer(@Value("${stripe.api.key}") String apiKey) {
        Stripe.apiKey = apiKey;
        return apiKey;
    }
}
