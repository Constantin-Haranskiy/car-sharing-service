package com.car.service.core.repository;

import com.car.service.core.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.email=:email")
    Optional<User> findByEmail(@Param("email") String email);

    Boolean existsByEmail(String email);
}
