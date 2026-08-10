package com.car.service.core.service.impl;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import com.car.service.core.exception.EntityAlreadyExistsException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.mapper.CarMapper;
import com.car.service.core.model.Car;
import com.car.service.core.repository.CarRepository;
import com.car.service.core.service.CarService;
import jakarta.transaction.Transactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class CarServiceImpl implements CarService {
    private final CarRepository carRepository;
    private final CarMapper carMapper;

    @Override
    public CarDetailedDto getCarById(Long id) {
        return carMapper.toDetailedDto(carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found car with id: " + id)));
    }

    @Override
    public Page<CarDto> getAllCars(Pageable pageable) {
        return carRepository.findAll(pageable)
                .map(carMapper::toDto);
    }

    @Override
    public CarDetailedDto addCar(CreateCarDto createCarDto) {
        Optional<Car> carFromBd = carRepository.findByModelBrandAndType(createCarDto.getModel(),
                createCarDto.getBrand(), createCarDto.getType());

        if (carFromBd.isPresent()) {
            throw new EntityAlreadyExistsException(
                    "Car with properties model: " + createCarDto.getModel() + ", brand: "
                            + createCarDto.getBrand() + ", type: " + createCarDto.getType()
                            .name() + " is already exists");
        }

        return carMapper.toDetailedDto(carRepository.save(carMapper.toModel(createCarDto)));
    }

    @Override
    public CarDetailedDto updateCar(UpdateCarDto updateCarDto, Long id) {
        Car carFromBd = carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found car with id: " + id));

        carMapper.updateCar(carFromBd, updateCarDto);
        return carMapper.toDetailedDto(carRepository.save(carFromBd));
    }

    @Override
    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }
}
