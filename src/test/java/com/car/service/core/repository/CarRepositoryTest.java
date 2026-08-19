package com.car.service.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.car.service.core.model.Car;
import com.car.service.core.util.CarDataFactory;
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
class CarRepositoryTest {
    private Car defaultCar;

    @Autowired
    private CarRepository carRepository;

    @BeforeEach
    void setUp() {
        defaultCar = CarDataFactory.toyotaCamryCar();
    }

    @Test
    @DisplayName("Verify findById() returns car with same id")
    @Sql(scripts = {
            "classpath:database/cars/add-two-cars-to-cars-table.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByModelBrandAndType_ValidProperties_ReturnsCar() {
        Optional<Car> optionalCar =
                carRepository.findByModelBrandAndType(defaultCar.getModel(), defaultCar.getBrand(),
                        defaultCar.getType());

        assertTrue(optionalCar.isPresent());
        Car carFromDb = optionalCar.get();
        carEquals(carFromDb, defaultCar);
    }

    @Test
    @DisplayName("Verify findById() returns car with same id")
    @Sql(scripts = {
            "classpath:database/cars/add-two-cars-to-cars-table.sql"}, executionPhase =
            Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "classpath:database/cars/delete-all-cars.sql"}, executionPhase =
            Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAvailable_ValidIdAndInventory_ReturnsCar() {
        Optional<Car> optionalCar = carRepository.findAvailable(defaultCar.getId());

        assertTrue(optionalCar.isPresent());
        Car carFromDb = optionalCar.get();
        carEquals(carFromDb, defaultCar);
    }

    private static void carEquals(Car expected, Car actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getBrand(), actual.getBrand());
        assertEquals(expected.getModel(), actual.getModel());
        assertEquals(expected.getType(), actual.getType());
        assertEquals(expected.getInventory(), actual.getInventory());
        assertEquals(expected.getDailyFee(), actual.getDailyFee());
        assertEquals(expected.getIsDeleted(), actual.getIsDeleted());
    }
}