package com.car.service.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.car.service.core.model.Role;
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
class RoleRepositoryTest {
    private static final Long CUSTOMER_ROLE_ID = 1L;
    private Role customerRole;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        customerRole = new Role();
        customerRole.setId(CUSTOMER_ROLE_ID);
        customerRole.setName(Role.RoleName.CUSTOMER);
    }

    @Test
    @DisplayName("Verify findByName() returns role")
    void findByName_ValidRoleName_ReturnsRole() {
        Optional<Role> optionalRole = roleRepository.findByName(Role.RoleName.CUSTOMER);

        assertTrue(optionalRole.isPresent());
        Role roleFromDb = optionalRole.get();
        roleEquals(customerRole, roleFromDb);
    }

    private static void roleEquals(Role expected, Role actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
    }
}