package com.car.service.core.factory.impl;

import com.car.service.core.factory.NotificationMessageFactory;
import com.car.service.core.model.Payment;
import com.car.service.core.model.Rental;
import com.car.service.core.util.TelegramStylesUtil;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TelegramNotificationMessageFactory implements NotificationMessageFactory {
    private static final String MESSAGE_SEPARATOR = "\n\n";
    private static final String CONTENT_SEPARATOR = "\n";

    private static final String NO_OVERDUE_RENTALS_MESSAGE = "No rentals overdue today!";
    private static final String NEW_RENTAL_TITLE = "Rental started";
    private static final String STOP_RENTAL_TITLE = "Rental stopped";
    private static final String RENTAL_TEMPLATE = """
            Rental ID: %d
            User ID: %d
            Car: %s %s (ID: %d)
            """;
    private static final String APPROACHING_OVERDUE_TITLE =
            "Rentals are approaching its return date:";
    private static final String APPROACHING_OVERDUE_TEMPLATE = """
            Rental ID: %d
            User ID: %d
            Car: %s %s (ID: %d)
            Return date: %s
            """;
    private static final String OVERDUE_TITLE = "Rentals are overdue:";
    private static final String OVERDUE_TEMPLATE = """
            Rental ID: %d
            User ID: %d
            Car: %s %s (ID: %d)
            Expected return date: %s
            """;
    private static final String SUCCESSFUL_PAYMENT_TITLE = "Payment successful";
    private static final String CANCEL_PAYMENT_TITLE = "Payment canceled";
    private static final String PAYMENT_TEMPLATE = """
            Payment ID: %d
            Rental ID: %d
            User ID: %d
            Car: %s %s (ID: %d)
            Amount: %s USD
            """;

    @Override
    public String buildNewRentalMessage(Rental rental) {
        return buildRentalMessage(rental, NEW_RENTAL_TITLE);
    }

    @Override
    public String buildStopRentalMessage(Rental rental) {
        return buildRentalMessage(rental, STOP_RENTAL_TITLE);
    }

    private String buildRentalMessage(Rental rental, String title) {
        String content = RENTAL_TEMPLATE.formatted(rental.getId(), rental
                .getUser()
                .getId(), rental
                .getCar()
                .getBrand(), rental
                .getCar()
                .getModel(), rental
                .getCar()
                .getId());
        return TelegramStylesUtil.italic(title) + TelegramStylesUtil.quote(content);
    }

    @Override
    public String buildRentalsStatusMessage(List<Rental> rentals) {
        if (rentals.isEmpty()) {
            return NO_OVERDUE_RENTALS_MESSAGE;
        }

        StringBuilder sbApproachingOverdueMessage = new StringBuilder();
        StringBuilder sbOverdueMessage = new StringBuilder();
        StringBuilder sbRentalsStatusMessage = new StringBuilder();

        for (Rental rental : rentals) {
            if (rental
                    .getReturnDate()
                    .isAfter(LocalDate.now())) {
                sbApproachingOverdueMessage.append(
                        TelegramStylesUtil.quote(buildApproachingOverdueContent(rental)));
                sbApproachingOverdueMessage.append(CONTENT_SEPARATOR);
            } else {
                sbOverdueMessage.append(TelegramStylesUtil.quote(buildOverdueContent(rental)));
                sbOverdueMessage.append(CONTENT_SEPARATOR);
            }
        }

        if (!sbApproachingOverdueMessage.isEmpty()) {
            sbRentalsStatusMessage
                    .append(TelegramStylesUtil.italic(APPROACHING_OVERDUE_TITLE))
                    .append(CONTENT_SEPARATOR)
                    .append(sbApproachingOverdueMessage);
        }

        if (!sbRentalsStatusMessage.isEmpty() && !sbOverdueMessage.isEmpty()) {
            sbRentalsStatusMessage.append(MESSAGE_SEPARATOR);
        }

        if (!sbOverdueMessage.isEmpty()) {
            sbRentalsStatusMessage
                    .append(TelegramStylesUtil.italic(OVERDUE_TITLE))
                    .append(CONTENT_SEPARATOR)
                    .append(sbOverdueMessage);
        }

        return sbRentalsStatusMessage.toString();
    }

    private String buildApproachingOverdueContent(Rental rental) {
        return APPROACHING_OVERDUE_TEMPLATE.formatted(rental.getId(), rental
                .getUser()
                .getId(), rental
                .getCar()
                .getBrand(), rental
                .getCar()
                .getModel(), rental
                .getCar()
                .getId(), rental.getReturnDate());
    }

    private String buildOverdueContent(Rental rental) {
        return OVERDUE_TEMPLATE.formatted(rental.getId(), rental
                .getUser()
                .getId(), rental
                .getCar()
                .getBrand(), rental
                .getCar()
                .getModel(), rental
                .getCar()
                .getId(), rental.getReturnDate());
    }

    @Override
    public String buildSuccessfulPaymentMessage(Payment payment) {
        return buildPaymentMessage(payment, SUCCESSFUL_PAYMENT_TITLE);
    }

    @Override
    public String buildCancelPaymentMessage(Payment payment) {
        return buildPaymentMessage(payment, CANCEL_PAYMENT_TITLE);
    }

    private String buildPaymentMessage(Payment payment, String title) {
        String content = PAYMENT_TEMPLATE.formatted(payment.getId(), payment
                .getRental()
                .getId(), payment
                .getRental()
                .getUser()
                .getId(), payment
                .getRental()
                .getCar()
                .getBrand(), payment
                .getRental()
                .getCar()
                .getModel(), payment
                .getRental()
                .getCar()
                .getId(), payment.getAmountToPay());
        return TelegramStylesUtil.italic(title) + CONTENT_SEPARATOR + TelegramStylesUtil.quote(
                content);
    }
}
