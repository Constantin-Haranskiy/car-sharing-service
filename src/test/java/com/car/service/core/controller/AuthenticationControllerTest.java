package com.car.service.core.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.car.service.core.dto.LoginUserRequestDto;
import com.car.service.core.dto.LoginUserResponseDto;
import com.car.service.core.dto.RegisterUserRequestDto;
import com.car.service.core.dto.UserDto;
import com.car.service.core.model.User;
import com.car.service.core.util.UserDataFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.shaded.org.apache.commons.lang3.builder.EqualsBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthenticationControllerTest {
    private static MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private UserDto defaultUserDto;
    private RegisterUserRequestDto registerUserDto;
    private LoginUserRequestDto loginUserDto;

    @BeforeAll
    static void setup(@Autowired WebApplicationContext applicationContext) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();
    }

    @BeforeEach
    void setUp() {
        User defaultUser = UserDataFactory.defaultUser();
        defaultUserDto = UserDataFactory.toDto(defaultUser);
        registerUserDto = UserDataFactory.toRegisterRequestDto(defaultUser);
        loginUserDto = UserDataFactory.toLoginRequestDto(defaultUser);
    }

    @Test
    @DisplayName("Verify register() returns registered User as UserDto")
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void register_ValidRequestDto_ReturnsUserDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(registerUserDto);

        String jsonResponse = mockMvc
                .perform(post(UserDataFactory.REGISTER_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto actual = objectMapper.readValue(jsonResponse, UserDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultUserDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify login() returns token")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void login_ValidRequestDto_ReturnsUserDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(loginUserDto);

        String jsonResponse = mockMvc
                .perform(post(UserDataFactory.LOGIN_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        LoginUserResponseDto actual =
                objectMapper.readValue(jsonResponse, LoginUserResponseDto.class);

        assertNotNull(actual);
        assertNotNull(actual.getToken());
    }
}