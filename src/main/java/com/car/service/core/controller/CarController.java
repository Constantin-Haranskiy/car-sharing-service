package com.car.service.core.controller;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import com.car.service.core.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cars")
@Tag(name = "Car management", description = "Endpoints for managing cars")
public class CarController {
    private final CarService carService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create car", description = "Adds a new car to the fleet. Available to "
            + "managers only")
    public CarDetailedDto addCar(@RequestBody @Valid CreateCarDto createCarDto) {
        return carService.addCar(createCarDto);
    }

    @GetMapping
    @Operation(summary = "Get all cars", description = "Returns a paginated list of all available"
            + " cars")
    public Page<CarDto> getAllCars(Pageable pageable) {
        return carService.getAllCars(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get car by id", description = "Returns detailed information about a "
            + "single car by its id")
    public CarDetailedDto getCar(@PathVariable Long id) {
        return carService.getCarById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Delete car", description = "Removes a car from the fleet by its id. "
            + "Available to managers only")
    public void deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update car", description = "Updates the details of an existing car. "
            + "Available to managers only")
    public CarDetailedDto updateCar(@RequestBody @Valid UpdateCarDto updateCarDto,
                                    @PathVariable Long id) {
        return carService.updateCar(updateCarDto, id);
    }
}
