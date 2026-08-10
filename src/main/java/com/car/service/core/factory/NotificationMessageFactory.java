package com.car.service.core.factory;

import com.car.service.core.model.Payment;
import com.car.service.core.model.Rental;
import java.util.List;

public interface NotificationMessageFactory {
    String buildNewRentalMessage(Rental rental);

    String buildStopRentalMessage(Rental rental);

    String buildRentalsStatusMessage(List<Rental> rentals);

    String buildSuccessfulPaymentMessage(Payment payment);

    String buildCancelPaymentMessage(Payment payment);
}
