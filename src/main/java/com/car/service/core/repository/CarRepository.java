package com.car.service.core.repository;

import com.car.service.core.model.Car;
import com.car.service.core.model.CarType;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("SELECT c FROM Car c WHERE c.model = :model AND c.brand = :brand AND c.type = :type")
    Optional<Car> findByModelBrandAndType(@Param("model") String model,
                                          @Param("brand") String brand,
                                          @Param("type") CarType type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000")})
    @Query("SELECT c FROM Car c WHERE c.id = :id AND c.inventory > 0")
    Optional<Car> findAvailable(@Param("id") Long id);
}
