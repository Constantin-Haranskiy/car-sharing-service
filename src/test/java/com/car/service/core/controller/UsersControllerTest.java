package com.car.service.core.controller;

import static com.car.service.core.util.UserDataFactory.USERS_ME_URI;
import static com.car.service.core.util.UserDataFactory.USERS_UPDATE_URI_TEMPLATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.car.service.core.dto.UpdateUserInfoRequestDto;
import com.car.service.core.dto.UpdateUserRoleRequestDto;
import com.car.service.core.dto.UserDetailedDto;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.shaded.org.apache.commons.lang3.builder.EqualsBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UsersControllerTest {
    private static MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private User defaultUser;
    private UserDto defaultUserDto;
    private UserDetailedDto defaultDetailedDto;
    private UpdateUserInfoRequestDto defaultUpdateInfoRequestDto;
    private UpdateUserRoleRequestDto defaultUpdateRoleRequestDto;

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
        defaultUserDto = UserDataFactory.toDto(defaultUser);
        defaultDetailedDto = UserDataFactory.toDetailedDto(defaultUser);
        defaultUpdateInfoRequestDto = UserDataFactory.toUpdateInfoRequestDto(defaultUser);
        defaultUpdateRoleRequestDto = UserDataFactory.toUpdateRoleRequestDto(defaultUser);
    }

    @Test
    @DisplayName("Verify updateUserRole() returns updated User as UserDetailedDto")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @WithMockUser(username = "Manager", roles = {"MANAGER"})
    void updateUserRole_ValidRequestDto_ReturnsUserDetailedDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(defaultUpdateRoleRequestDto);

        String jsonResponse = mockMvc
                .perform(post(USERS_UPDATE_URI_TEMPLATE.formatted(defaultUser.getId()))
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDetailedDto actual = objectMapper.readValue(jsonResponse, UserDetailedDto.class);
        assertTrue(EqualsBuilder.reflectionEquals(defaultDetailedDto, actual, "id"));
    }

    @Test
    @DisplayName("Verify getUserInfo() method works")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getUserInfo_ValidRequest_ReturnsUserDto() throws Exception {
        String jsonResponse = mockMvc
                .perform(get(UserDataFactory.USERS_ME_URI).with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto actual = objectMapper.readValue(jsonResponse, UserDto.class);

        assertEquals(actual, defaultUserDto);
    }

    @Test
    @DisplayName("Verify updateUserInfo() returns updated User as UserDetailedDto")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void updateUserInfo_ValidRequestDto_ReturnsUserDto() throws Exception {
        String jsonRequest = objectMapper.writeValueAsString(defaultUpdateInfoRequestDto);

        String jsonResponse = mockMvc
                .perform(patch(USERS_ME_URI)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(defaultUser)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto actual = objectMapper.readValue(jsonResponse, UserDto.class);
        assertEquals(actual, defaultUserDto);
    }
}