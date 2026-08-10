package com.car.service.core.repository;

import com.car.service.core.model.Rental;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RentalRepository
        extends JpaRepository<Rental, Long>, JpaSpecificationExecutor<Rental> {

    @EntityGraph(attributePaths = "car")
    Optional<Rental> findById(Long id);

    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user u LEFT JOIN r.car WHERE u.id = :userId "
            + "AND r.actualReturnDate IS NULL")
    Optional<Rental> findActiveRentalByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user u LEFT JOIN r.car WHERE u.id = :userId "
            + "AND r.id = :id")
    Optional<Rental> findRentalByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT r FROM Rental r LEFT JOIN FETCH r.user u LEFT JOIN FETCH r.car WHERE r"
            + ".returnDate <= :date AND r.actualReturnDate IS NULL ORDER BY r.returnDate")
    List<Rental> findByReturnDateLessThan(LocalDate date);
}
