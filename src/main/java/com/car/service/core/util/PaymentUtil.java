package com.car.service.core.util;

import com.car.service.core.model.Car;
import com.car.service.core.model.Rental;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentUtil {
    // --- Page content ---
    public static final String SUCCESSFUL_PAYMENT_PAGE_CONTENT = "Payment succeeded";
    public static final String CANCELED_PAYMENT_PAGE_CONTENT =
            "Payment cancelled. Pay attention the payment session is available for only 24 hours";
    public static final String ALREADY_PAYED_PAGE_CONTENT = "Payment already paid successfully";

    // --- URI ---
    private static final String SUCCESS_PAYMENT_URI_TEMPLATE =
            "%s/payments/success/{CHECKOUT_SESSION_ID}";
    private static final String CANCEL_PAYMENT_URI_TEMPLATE =
            "%s/payments/cancel/{CHECKOUT_SESSION_ID}";
    private static final String PAYMENT_NAME_TEMPLATE = "Rental car: %s %s";

    @Value("${fine.multiplier}")
    private Double fineMultiplier;

    public String getSuccessUri() {
        return SUCCESS_PAYMENT_URI_TEMPLATE.formatted(ServletUtil.getBaseUri());
    }

    public String getCancelUri() {
        return CANCEL_PAYMENT_URI_TEMPLATE.formatted(ServletUtil.getBaseUri());
    }

    public String getPaymentName(Car car) {
        return PAYMENT_NAME_TEMPLATE.formatted(car.getBrand(), car.getModel());
    }

    public BigDecimal calculatePaymentAmount(Rental rental) {
        long rentalDays = ChronoUnit.DAYS.between(rental.getRentalDate(), rental.getReturnDate());
        BigDecimal paymentAmount = rental
                .getCar()
                .getDailyFee()
                .multiply(BigDecimal.valueOf(rentalDays));
        if (rental.isRentOverdue()) {
            long overdueDays =
                    ChronoUnit.DAYS.between(rental.getReturnDate(), rental.getActualReturnDate());
            paymentAmount = paymentAmount.add(BigDecimal
                    .valueOf(overdueDays * fineMultiplier)
                    .multiply(rental
                            .getCar()
                            .getDailyFee()));
        }
        return paymentAmount;
    }
}
