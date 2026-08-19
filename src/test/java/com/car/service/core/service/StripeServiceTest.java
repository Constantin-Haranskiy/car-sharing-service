package com.car.service.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

import com.car.service.core.exception.ExceptionMessages;
import com.car.service.core.exception.StripeSessionException;
import com.car.service.core.model.StripePaymentStatus;
import com.car.service.core.service.impl.StripeServiceImpl;
import com.car.service.core.util.SessionDataFactory;
import com.stripe.exception.InvalidRequestException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class StripeServiceTest {
    private static final InvalidRequestException dummyInvalidRequestException =
            new InvalidRequestException("", null, null, null, 400, null);

    private StripeServiceImpl stripeService;
    private SessionCreateParams defaultSessionParams;
    private Session defaultSession;

    @BeforeEach
    void setUp() {
        defaultSessionParams = SessionDataFactory.dummySessionParams();
        defaultSession = SessionDataFactory.dummySession();
        stripeService = new StripeServiceImpl();
    }

    @Test
    @DisplayName("Verify createSession() works")
    void createSession_WithValidParams_ReturnsSession() {
        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic
                    .when(() -> Session.create(defaultSessionParams))
                    .thenReturn(defaultSession);

            Session actual = stripeService.createSession(defaultSessionParams);

            assertEquals(defaultSession, actual);
            mockedStatic.verify(() -> Session.create(defaultSessionParams), times(1));
        }
    }

    @Test
    @DisplayName("Verify createSession() throws StripeSessionException")
    void createSession_WhenStripeThrowsException_ThrowsStripeSessionException() {
        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic
                    .when(() -> Session.create(defaultSessionParams))
                    .thenThrow(dummyInvalidRequestException);

            Exception exception = assertThrows(StripeSessionException.class,
                    () -> stripeService.createSession(defaultSessionParams));

            assertTrue(exception
                    .getMessage()
                    .startsWith(ExceptionMessages.STRIPE_SESSION_CREATE_ERROR.formatted("")));
        }
    }

    @Test
    @DisplayName("Verify isSessionPayed() works")
    void isSessionPayed_WithPaidStatus_ReturnsTrue() {
        defaultSession.setPaymentStatus(StripePaymentStatus.PAID.getValue());
        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic
                    .when(() -> Session.retrieve(defaultSession.getId()))
                    .thenReturn(defaultSession);

            Boolean actual = stripeService.isSessionPayed(defaultSession.getId());

            assertTrue(actual);
            mockedStatic.verify(() -> Session.retrieve(defaultSession.getId()), times(1));
        }
    }

    @Test
    @DisplayName("Verify isSessionPayed() throws StripeSessionException")
    void isSessionPayed_WhenStripeThrowsException_ThrowsStripeSessionException() {
        try (MockedStatic<Session> mockedStatic = mockStatic(Session.class)) {
            mockedStatic
                    .when(() -> Session.retrieve(defaultSession.getId()))
                    .thenThrow(dummyInvalidRequestException);

            Exception exception = assertThrows(StripeSessionException.class,
                    () -> stripeService.isSessionPayed(defaultSession.getId()));

            assertTrue(exception
                    .getMessage()
                    .startsWith(ExceptionMessages.STRIPE_PAYMENT_STATUS_ERROR.formatted("")));
        }
    }
}