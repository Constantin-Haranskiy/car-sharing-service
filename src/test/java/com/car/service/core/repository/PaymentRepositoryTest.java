package com.car.service.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.car.service.core.model.Payment;
import com.car.service.core.model.User;
import com.car.service.core.util.PaymentDataFactory;
import com.car.service.core.util.UserDataFactory;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PaymentRepositoryTest {
    private Payment defaultPayment;
    private User defaultUser;

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void setUp() {
        defaultPayment = PaymentDataFactory.payedPayment();
        defaultUser = UserDataFactory.defaultUser();
    }

    @Test
    @DisplayName("Verify findPaymentByIdAndUserId() returns payment")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",
            "classpath:database/payments/add-one-payment.sql",

    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findPaymentByIdAndUserId_ValidUserId_ReturnsPaymentPage() {
        Page<Payment> paymentPage =
                paymentRepository.findByOptionalUserId(defaultUser.getId(), PageRequest.of(0, 10));

        assertFalse(paymentPage.isEmpty());
        assertFalse(paymentPage
                .getContent()
                .isEmpty());
        assertEquals(1, paymentPage
                .getContent()
                .size());

        Payment paymentFromDb = paymentPage
                .getContent()
                .get(0);
        paymentEquals(defaultPayment, paymentFromDb);
    }

    @Test
    @DisplayName("Verify findPaymentByIdAndUserId() returns payment")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",
            "classpath:database/payments/add-one-payment.sql",

    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findPaymentByIdAndUserId_ValidIdAndUserId_ReturnsPayment() {
        Optional<Payment> optionalPayment =
                paymentRepository.findPaymentBySessionId(defaultPayment.getSessionId());
        assertTrue(optionalPayment.isPresent());

        Payment paymentFromDb = optionalPayment.get();
        paymentEquals(defaultPayment, paymentFromDb);
    }

    private static void paymentEquals(Payment expected, Payment actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(0, expected
                .getAmountToPay()
                .compareTo(actual.getAmountToPay()));
        assertEquals(expected
                .getRental()
                .getId(), actual
                .getRental()
                .getId());
        assertEquals(expected.getStatus(), actual.getStatus());
        assertEquals(expected.getType(), actual.getType());
        assertEquals(expected.getSessionUrl(), actual.getSessionUrl());
        assertEquals(expected.getSessionId(), actual.getSessionId());
    }
}