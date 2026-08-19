package com.car.service.core.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.model.Rental;
import com.car.service.core.model.User;
import com.car.service.core.service.NotificationService;
import com.car.service.core.util.RentalDataFactory;
import com.car.service.core.util.RestPageImpl;
import com.car.service.core.util.UserDataFactory;
import java.util.Map;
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
class RentalControllerTest {
    private static MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private Rental defaultRental;
    private RentalDetailedDto defaultDetailedDto;
    private RentalRequestDto defaultRequestDto;
    private User defaultUser;
    private Map<Long, RentalDto> defaultRentalMap;

    @MockitoBean
    private NotificationService notificationService;

    @BeforeAll
    static void setup(@Autowired WebApplicationContext applicationContext) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();
    }

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
        defaultRental = RentalDataFactory.notReturnedRental();
        defaultRequestDto = RentalDataFactory.toRentalRequestDto(defaultRental);
        defaultDetailedDto = RentalDataFactory.toRentalDetailedDto(defaultRental);

        defaultRentalMap = Map.of(RentalDataFactory.NOT_RETURNED_RENTAL_ID,
                RentalDataFactory.notReturnedRentalDto(),
                RentalDataFactory.ACTIVE_RETURNED_ON_TIME_RENTAL_ID,
                RentalDataFactory.returnedOnTimeRentalDto());
    }

    @Test
    @DisplayName("Verify startRental() returns saved RentalDetailedDto")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void startRental_ValidRequestDto_ReturnsRentalDetailedDto() throws Exception {
        RentalDetailedDto detailedDto =
                RentalDataFactory.rentalDetailedDtoFromRequest(defaultRequestDto);

        String jsonRequest = objectMapper.writeValueAsString(defaultRequestDto);
        String jsonResponse = mockMvc
                .perform(post(RentalDataFactory.RENTALS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(defaultUser)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        RentalDetailedDto actual = objectMapper.readValue(jsonResponse, RentalDetailedDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(detailedDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify stopRental() returns stoped RentalDetailedDto")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void stopRental_ValidRentalDto_ReturnsRentalDetailedDto() throws Exception {
        mockMvc
                .perform(post(RentalDataFactory.STOP_RENTAL_URI_TEMPLATE.formatted(
                        defaultRental.getId())).with(user(defaultUser)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Verify getRental() returns RentalDetailedDto from DB")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getRental_ValidId_ReturnsRentalDetailedDto() throws Exception {
        String jsonResponse = mockMvc
                .perform(get(RentalDataFactory.RENTALS_URI + "/" + defaultRental.getId()).with(
                        user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        RentalDetailedDto actual = objectMapper.readValue(jsonResponse, RentalDetailedDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultDetailedDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify getRentals() returns RentalDetailedDtos from DB")
    @Sql(scripts = {"classpath:database/cars/add-two-cars-to-cars-table.sql",
            "classpath:database/users/add-one-customer.sql",
            "classpath:database/rentals/add-two-rentals.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {"classpath:database/rentals/delete-all-rentals.sql",
            "classpath:database/cars/delete-all-cars.sql",
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getRentals_ValidPage_ReturnsPageOfRentalDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(PageRequest.of(0, 10));

        String jsonResponse = mockMvc
                .perform(get(RentalDataFactory.RENTALS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        var actual =
                objectMapper.readValue(jsonResponse, new TypeReference<RestPageImpl<RentalDto>>() {
                });
        assertEquals(defaultRentalMap.size(), actual
                .getContent()
                .size());
        for (RentalDto actualDto : actual.getContent()) {
            RentalDto expectedDto = defaultRentalMap.get(actualDto.getId());
            assertEquals(expectedDto, actualDto);
        }
    }
}