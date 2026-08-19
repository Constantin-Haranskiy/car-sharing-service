package com.car.service.core.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.model.Car;
import com.car.service.core.util.CarDataFactory;
import com.car.service.core.util.RestPageImpl;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.shaded.org.apache.commons.lang3.builder.EqualsBuilder;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CarControllerTest {
    private static MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private Car defaultCar;
    private CarDetailedDto defaultDetailedDto;
    private CreateCarDto defaultCreateDto;
    private Map<Long, CarDto> defaultCarMap;

    @BeforeAll
    static void setup(@Autowired WebApplicationContext applicationContext) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();
    }

    @BeforeEach
    void setUp() {
        defaultCar = CarDataFactory.toyotaCamryCar();
        defaultCreateDto = CarDataFactory.toCreateRequestDto(defaultCar);
        defaultDetailedDto = CarDataFactory.toCarDetailedDto(defaultCar);

        defaultCarMap =
                Map.of(CarDataFactory.TOYOTA_CAMRY_CAR_ID, CarDataFactory.toyotaCamryCarDto(),
                        CarDataFactory.HONDA_CRV_CAR_ID, CarDataFactory.hondaCrvCarDto());
    }

    @Test
    @DisplayName("Verify createCar() returns saved Car as CarDto")
    @WithMockUser(username = "Manager", roles = {"MANAGER"})
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void createCar_ValidRequestDto_ReturnsCarDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(defaultCreateDto);

        String jsonResponse = mockMvc
                .perform(post(CarDataFactory.CARS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CarDetailedDto actual = objectMapper.readValue(jsonResponse, CarDetailedDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultDetailedDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify findAll() method works")
    @Sql(scripts = {
            "classpath:database/cars/add-two-cars-to-cars-table.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getAll_ValidPageable_ReturnsPage() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(PageRequest.of(0, 10));

        String jsonResponse = mockMvc
                .perform(get(CarDataFactory.CARS_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var actual =
                objectMapper.readValue(jsonResponse, new TypeReference<RestPageImpl<CarDto>>() {
                });

        assertEquals(defaultCarMap.size(), actual
                .getContent()
                .size());
        for (CarDto actualDto : actual.getContent()) {
            CarDto expectedDto = defaultCarMap.get(actualDto.getId());
            assertEquals(expectedDto, actualDto);
        }
    }

    @Test
    @DisplayName("Verify getCarById() returns Car by valid id")
    @Sql(scripts = {
            "classpath:database/cars/add-two-cars-to-cars-table.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getCarById_ValidId_ReturnsCarDto() throws Exception {
        String jsonResponse = mockMvc
                .perform(get(CarDataFactory.CARS_URI + "/" + defaultCar.getId()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CarDetailedDto actual = objectMapper.readValue(jsonResponse, CarDetailedDto.class);
        assertEquals(defaultDetailedDto, actual);
    }

    @Test
    @DisplayName("Verify deleteCar() removes Car by valid id")
    @WithMockUser(username = "Manager", roles = {"MANAGER"})
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void deleteCar_ValidId_ReturnsNoContent() throws Exception {
        mockMvc
                .perform(delete(CarDataFactory.CARS_URI + "/" + defaultCar.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Verify updateCar() updates Car and returns CarDto")
    @WithMockUser(username = "Manager", roles = {"MANAGER"})
    @Sql(scripts = {
            "classpath:database/cars/add-two-cars-to-cars-table.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void updateCar_ValidRequestDtoAndId_ReturnsCarDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(defaultCreateDto);

        String jsonResponse = mockMvc
                .perform(patch(CarDataFactory.CARS_URI + "/" + defaultCar.getId())
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CarDetailedDto actual = objectMapper.readValue(jsonResponse, CarDetailedDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultDetailedDto, actual));
    }
}