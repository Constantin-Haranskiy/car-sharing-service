package com.car.service.core.timer;

import com.car.service.core.factory.NotificationMessageFactory;
import com.car.service.core.model.Rental;
import com.car.service.core.repository.RentalRepository;
import com.car.service.core.service.NotificationService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverdueRentalsScheduler {
    private final NotificationMessageFactory messageFactory;
    private final RentalRepository rentalRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "${notification.timer.cron}")
    public void scheduledRentalsScheduler() {
        List<Rental> rentalsToReview = rentalRepository.findByReturnDateLessThan(LocalDate
                .now()
                .plusDays(1));

        notificationService.sendNotification(
                messageFactory.buildRentalsStatusMessage(rentalsToReview));
    }
}
