package com.car.service.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.car.service.core.model.User;
import com.car.service.core.util.UserDataFactory;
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
class UserRepositoryTest {
    private User defaultUser;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
    }

    @Test
    @DisplayName("Verify findByEmail() returns user with same email")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByEmaile_ValidEmail_ReturnsUser() {
        Optional<User> optionalUser = userRepository.findByEmail(defaultUser.getEmail());

        assertTrue(optionalUser.isPresent());
        User userFromDb = optionalUser.get();
        userEquals(userFromDb, defaultUser);
    }

    @Test
    @DisplayName("Verify existsByEmail() returns true")
    @Sql(scripts = {
            "classpath:database/users/add-one-customer.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/users/delete-all-customers.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void existsByEmail_ValidEmail_ReturnsTrue() {
        Boolean userExists = userRepository.existsByEmail(defaultUser.getEmail());

        assertTrue(userExists);
    }

    private static void userEquals(User expected, User actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getEmail(), actual.getEmail());
        assertEquals(expected.getPassword(), actual.getPassword());
        assertEquals(expected.getFirstName(), actual.getFirstName());
        assertEquals(expected.getLastName(), actual.getLastName());
        assertEquals(expected.getIsDeleted(), actual.getIsDeleted());
    }
}