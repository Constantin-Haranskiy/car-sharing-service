package com.car.service.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.car.service.core.model.Rental;
import com.car.service.core.model.User;
import com.car.service.core.util.RentalDataFactory;
import com.car.service.core.util.UserDataFactory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RentalRepositoryTest {
    private Rental activeRental;
    private Rental returnedRental;
    private User defaultUser;

    @Autowired
    private RentalRepository rentalRepository;

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
        activeRental = RentalDataFactory.notReturnedRental();
        returnedRental = RentalDataFactory.returnedOnTimeRental();
    }

    @Test
    @DisplayName("Verify findRentalByIdAndUserId() returns rental")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",

    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findRentalByIdAndUserId_ValidIdAndUserId_ReturnsRental() {
        Optional<Rental> optionalRental = rentalRepository.findRentalByIdAndUserId(
                RentalDataFactory.ACTIVE_RETURNED_ON_TIME_RENTAL_ID, defaultUser.getId());

        assertTrue(optionalRental.isPresent());
        Rental rentalFromDb = optionalRental.get();
        rentalEquals(returnedRental, rentalFromDb);
    }

    @Test
    @DisplayName("Verify findActiveRentalByUserId() returns rental")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",

    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findActiveRentalByUserId_ValidUserId_ReturnsRental() {
        Optional<Rental> optionalRental =
                rentalRepository.findActiveRentalByUserId(defaultUser.getId());

        assertTrue(optionalRental.isPresent());
        Rental rentalFromDb = optionalRental.get();
        rentalEquals(activeRental, rentalFromDb);
    }

    @Test
    @DisplayName("Verify findByReturnDateLessThan() returns rental")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",

    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByReturnDateLessThan_ValidUserId_ReturnsRental() {
        List<Rental> rentals =
                rentalRepository.findByReturnDateLessThan(activeRental.getReturnDate());

        assertFalse(rentals.isEmpty());
        assertEquals(1, rentals.size());
        Rental rentalFromDb = rentals.get(0);
        rentalEquals(activeRental, rentalFromDb);
    }

    private static void rentalEquals(Rental expected, Rental actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getRentalDate(), actual.getRentalDate());
        assertEquals(expected.getReturnDate(), actual.getReturnDate());
        assertEquals(expected.getActualReturnDate(), actual.getActualReturnDate());
    }
}