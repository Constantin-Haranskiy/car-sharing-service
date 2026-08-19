package com.car.service.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.exception.AuthorizationException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.InvalidEntityStateException;
import com.car.service.core.mapper.PaymentMapper;
import com.car.service.core.model.Payment;
import com.car.service.core.model.User;
import com.car.service.core.repository.PaymentRepository;
import com.car.service.core.repository.RentalRepository;
import com.car.service.core.service.impl.PaymentServiceImpl;
import com.car.service.core.util.PaymentDataFactory;
import com.car.service.core.util.PaymentUtil;
import com.car.service.core.util.SessionDataFactory;
import com.car.service.core.util.StripeSessionUtil;
import com.car.service.core.util.UserDataFactory;
import com.car.service.core.util.UserUtil;
import com.stripe.model.checkout.Session;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
    private static final String NOT_FOUND_RENTAL_EXCEPTION = "Rental with id: %d not found";
    private static final String STILL_ACTIVE_RENTAL_EXCEPTION =
            "Payment cannot be created because rental with id: %d is still active";
    private static final String DONT_HAVE_PERMISSION_EXCEPTION =
            "User with id: %d does not have permission to view payments of other users";
    private static final String SESSION_NOT_PAYED_EXCEPTION =
            "Payment cannot be completed because Stripe session %s has not been paid";
    private static final String NOT_FOUND_PAYMENT_WITH_SESSION_EXCEPTION =
            "Payment with session id: %s not found";

    private Payment defaultPayment;
    private PaymentDto defaultPaymentDto;
    private CreatePaymentDto createPaymentDto;
    private Session defaultSession;
    private User defaultUser;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private StripeService stripeService;

    @Mock
    private StripeSessionUtil sessionUtil;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private UserUtil userUtil;

    @Mock
    private PaymentUtil paymentUtil;

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
        defaultPayment = PaymentDataFactory.payedPayment();
        defaultPaymentDto = PaymentDataFactory.payedPaymentDto();
        createPaymentDto = PaymentDataFactory.toCreatePaymentDto(defaultPayment);
        defaultSession = SessionDataFactory.createSessionByPayment(defaultPayment);
    }

    @Test
    @DisplayName("Verify createPayment() method works")
    public void createPayment_WithValidAuthAndRequestDto_ReturnsPaymentDto() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId())).thenReturn(Optional.ofNullable(defaultPayment.getRental()));
        when(stripeService.createSession(any())).thenReturn(defaultSession);
        when(paymentRepository.save(any())).thenReturn(defaultPayment);
        when(paymentMapper.toDto(defaultPayment)).thenReturn(defaultPaymentDto);
        when(paymentUtil.getSuccessUri()).thenReturn(defaultSession.getSuccessUrl());
        when(paymentUtil.getCancelUri()).thenReturn(defaultSession.getCancelUrl());
        when(paymentUtil.calculatePaymentAmount(defaultPayment.getRental())).thenReturn(
                defaultPayment.getAmountToPay());

        // WHEN
        PaymentDto savedPayment = paymentService.createPayment(authentication, createPaymentDto);

        // THEN
        assertEquals(savedPayment, defaultPaymentDto);
        verify(paymentMapper, times(1)).toDto(defaultPayment);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId());
        verify(paymentRepository, times(1)).save(any());
        verify(stripeService, times(1)).createSession(any());
        verify(sessionUtil, times(1)).getSessionParams(any(), any(), any(), any(), any());
        verify(paymentUtil, times(1)).calculatePaymentAmount(defaultPayment.getRental());
        verify(paymentUtil, times(1)).getSuccessUri();
        verify(paymentUtil, times(1)).getCancelUri();
        verify(paymentUtil, times(1)).getPaymentName(any());
        verifyNoMoreInteractions(paymentMapper, userUtil, rentalRepository, stripeService,
                paymentRepository, paymentUtil);
    }

    @Test
    @DisplayName("Verify createPayment() throws EntityNotFoundException")
    public void createPayment_WithNotValidRentalId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId())).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> paymentService.createPayment(authentication, createPaymentDto));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_RENTAL_EXCEPTION, createPaymentDto.getRentalId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId());
        verifyNoMoreInteractions(paymentMapper, rentalRepository);
    }

    @Test
    @DisplayName("Verify createPayment() throws InvalidEntityStateException")
    public void createPayment_WithActiveRentalId_ThrowsInvalidEntityStateException() {
        // GIVEN
        defaultPayment.getRental()
                .setActualReturnDate(null);
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId())).thenReturn(Optional.ofNullable(defaultPayment.getRental()));

        // WHEN
        Exception exception = assertThrows(InvalidEntityStateException.class,
                () -> paymentService.createPayment(authentication, createPaymentDto));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(STILL_ACTIVE_RENTAL_EXCEPTION, createPaymentDto.getRentalId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findRentalByIdAndUserId(createPaymentDto.getRentalId(),
                defaultUser.getId());
        verifyNoMoreInteractions(paymentMapper, rentalRepository);
    }

    @Test
    @DisplayName("Verify getRentals() method works")
    public void getRentals_WithValidAuthAndRentalId_ReturnsRentalDetailedDto() {
        // GIVEN
        Pageable pageable = PageRequest.of(0, 10);
        List<Payment> payments = List.of(defaultPayment);
        Page<Payment> paymentPage = new PageImpl<>(payments, pageable, payments.size());

        when(paymentRepository.findByOptionalUserId(defaultUser.getId(), pageable)).thenReturn(
                paymentPage);
        when(paymentMapper.toDto(defaultPayment)).thenReturn(defaultPaymentDto);
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);

        // WHEN
        Page<PaymentDto> actualPage =
                paymentService.getPayments(authentication, defaultUser.getId(), pageable);

        // THEN
        assertThat(actualPage).hasSize(payments.size());
        assertThat(actualPage.getContent()
                .get(0)).isEqualTo(defaultPaymentDto);

        verify(paymentMapper, times(1)).toDto(defaultPayment);
        verify(paymentRepository, times(1)).findByOptionalUserId(defaultUser.getId(), pageable);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verifyNoMoreInteractions(paymentMapper, paymentRepository, userUtil);
    }

    @Test
    @DisplayName("Verify getRentals() method throws AuthorizationException")
    public void getRentals_WithNotValidUserId_ThrowsAuthorizationException() {
        // GIVEN
        Long searchUserId = 10L;
        Pageable pageable = PageRequest.of(0, 10);
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);

        // WHEN
        Exception exception = assertThrows(AuthorizationException.class,
                () -> paymentService.getPayments(authentication, searchUserId, pageable));
        String actualMessage = exception.getMessage();
        String expectedMessage = String.format(DONT_HAVE_PERMISSION_EXCEPTION, defaultUser.getId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verifyNoMoreInteractions(userUtil);
    }

    @Test
    @DisplayName("Verify handleSucceedPayment() method works")
    public void handleSucceedPayment_WithValidSessionId_ReturnsSuccessMessage() {
        // GIVEN
        when(paymentRepository.findPaymentBySessionId(defaultSession.getId())).thenReturn(
                Optional.ofNullable(defaultPayment));
        when(stripeService.isSessionPayed(defaultSession.getId())).thenReturn(true);

        // WHEN
        String message = paymentService.handleSucceedPayment(defaultSession.getId());

        // THEN
        assertEquals(PaymentUtil.SUCCESSFUL_PAYMENT_PAGE_CONTENT, message);
        verify(paymentRepository, times(1)).findPaymentBySessionId(defaultSession.getId());
        verify(stripeService, times(1)).isSessionPayed(defaultSession.getId());
        verifyNoMoreInteractions(paymentRepository, stripeService);
    }

    @Test
    @DisplayName("Verify handleSucceedPayment() method throws EntityNotFoundException")
    public void handleSucceedPayment_WithNotValidSessionId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(paymentRepository.findPaymentBySessionId(defaultSession.getId())).thenReturn(
                Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> paymentService.handleSucceedPayment(defaultSession.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_PAYMENT_WITH_SESSION_EXCEPTION, defaultSession.getId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(paymentRepository, times(1)).findPaymentBySessionId(defaultSession.getId());
        verifyNoMoreInteractions(paymentRepository, stripeService);
    }

    @Test
    @DisplayName("Verify handleSucceedPayment() method throws InvalidEntityStateException")
    public void handleSucceedPayment_WithNotPayedSession_ThrowsInvalidEntityStateException() {
        // GIVEN
        when(paymentRepository.findPaymentBySessionId(defaultSession.getId())).thenReturn(
                Optional.ofNullable(defaultPayment));
        when(stripeService.isSessionPayed(defaultSession.getId())).thenReturn(false);

        // WHEN
        Exception exception = assertThrows(InvalidEntityStateException.class,
                () -> paymentService.handleSucceedPayment(defaultSession.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage = String.format(SESSION_NOT_PAYED_EXCEPTION, defaultSession.getId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(paymentRepository, times(1)).findPaymentBySessionId(defaultSession.getId());
        verify(stripeService, times(1)).isSessionPayed(defaultSession.getId());
        verifyNoMoreInteractions(paymentRepository, stripeService);
    }

    @Test
    @DisplayName("Verify handleCanceledPayment() method works")
    public void handleCanceledPayment_WithValidSessionId_ReturnsAlreadyPayedMessage() {
        // GIVEN
        when(paymentRepository.findPaymentBySessionId(defaultSession.getId())).thenReturn(
                Optional.ofNullable(defaultPayment));
        // WHEN
        String message = paymentService.handleCanceledPayment(defaultSession.getId());

        // THEN
        assertEquals(PaymentUtil.ALREADY_PAYED_PAGE_CONTENT, message);
        verify(paymentRepository, times(1)).findPaymentBySessionId(defaultSession.getId());
        verifyNoMoreInteractions(paymentRepository, stripeService);
    }

    @Test
    @DisplayName("Verify handleSucceedPayment() method throws EntityNotFoundException")
    public void handleCanceledPayment_WithNotValidSessionId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(paymentRepository.findPaymentBySessionId(defaultSession.getId())).thenReturn(
                Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> paymentService.handleCanceledPayment(defaultSession.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_PAYMENT_WITH_SESSION_EXCEPTION, defaultSession.getId());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(paymentRepository, times(1)).findPaymentBySessionId(defaultSession.getId());
        verifyNoMoreInteractions(paymentRepository, stripeService);
    }
}
