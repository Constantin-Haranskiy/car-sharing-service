package com.car.service.core.service;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarService {
    CarDetailedDto getCarById(Long id);

    Page<CarDto> getAllCars(Pageable pageable);

    CarDetailedDto addCar(CreateCarDto createCarDto);

    CarDetailedDto updateCar(UpdateCarDto updateCarDto, Long id);

    void deleteCar(Long id);
}
