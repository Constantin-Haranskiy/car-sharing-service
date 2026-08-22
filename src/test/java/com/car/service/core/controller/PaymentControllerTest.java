package com.car.service.core.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.model.Payment;
import com.car.service.core.model.PaymentStatus;
import com.car.service.core.model.User;
import com.car.service.core.service.StripeService;
import com.car.service.core.util.PaymentDataFactory;
import com.car.service.core.util.PaymentUtil;
import com.car.service.core.util.RestPageImpl;
import com.car.service.core.util.SessionDataFactory;
import com.car.service.core.util.UserDataFactory;
import com.stripe.model.checkout.Session;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.shaded.org.apache.commons.lang3.builder.EqualsBuilder;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentControllerTest {
    private static MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private PaymentDto defaultPaymentDto;
    private CreatePaymentDto createPaymentDto;
    private Session defaultSession;
    private User defaultUser;

    @MockitoBean
    private StripeService stripeService;

    @BeforeAll
    static void setup(@Autowired WebApplicationContext applicationContext) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();
    }

    @BeforeEach
    void setUp() {
        Payment defaultPayment = PaymentDataFactory.payedPayment();
        defaultPaymentDto = PaymentDataFactory.payedPaymentDto();
        createPaymentDto = PaymentDataFactory.toCreatePaymentDto(defaultPayment);
        defaultUser = UserDataFactory.defaultUser();
        defaultSession = SessionDataFactory.createSessionByPayment(defaultPayment);
    }

    @Test
    @DisplayName("Verify createPaymentSession() returns saved PaymentDto")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void createPaymentSession_ValidRequestDto_ReturnsPaymentDto() throws Exception {
        defaultPaymentDto.setStatus(PaymentStatus.PENDING);

        when(stripeService.createSession(any())).thenReturn(defaultSession);
        String jsonRequest = objectMapper.writeValueAsString(createPaymentDto);
        String jsonResponse = mockMvc
                .perform(post(PaymentDataFactory.PAYMENTS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(defaultUser)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PaymentDto actual = objectMapper.readValue(jsonResponse, PaymentDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultPaymentDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify getPayments() returns PaymentDtos from DB")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",
            "classpath:database/payments/add-one-payment.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getPayments_ValidPage_ReturnsPageOfPaymentDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(PageRequest.of(0, 10));

        String jsonResponse = mockMvc
                .perform(get(PaymentDataFactory.PAYMENTS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        var actual =
                objectMapper.readValue(jsonResponse, new TypeReference<RestPageImpl<PaymentDto>>() {
                });
        assertEquals(1, actual
                .getContent()
                .size());
        assertEquals(defaultPaymentDto, actual
                .getContent()
                .get(0));
    }

    @Test
    @DisplayName("Verify succeedPayment() returns success message")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",
            "classpath:database/payments/add-one-payment.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void succeedPayment_ValidPayment_ReturnsSuccessMessage() throws Exception {
        when(stripeService.isSessionPayed(any())).thenReturn(true);

        String jsonResponse = mockMvc
                .perform(get(PaymentDataFactory.SUCCESS_SESSION_URI_TEMPLATE.formatted(
                        defaultPaymentDto.getSessionId())).with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(PaymentUtil.SUCCESSFUL_PAYMENT_PAGE_CONTENT, jsonResponse);
    }

    @Test
    @DisplayName("Verify canceledPayment() returns already payed message")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql",
            "classpath:database/payments/add-one-payment.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/payments/delete-all-payments.sql",
            "classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void canceledPayment_ValidPayment_ReturnsAlreadyPayedMessage() throws Exception {
        defaultPaymentDto.setStatus(PaymentStatus.PENDING);
        String jsonResponse = mockMvc
                .perform(get(PaymentDataFactory.CANCEL_SESSION_URI_TEMPLATE.formatted(
                        defaultPaymentDto.getSessionId())).with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(PaymentUtil.ALREADY_PAYED_PAGE_CONTENT, jsonResponse);
    }
}