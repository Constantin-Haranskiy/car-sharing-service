package com.car.service.core.service.impl;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import com.car.service.core.exception.EntityAlreadyExistsException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.ExceptionMessages;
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
        return carMapper.toDetailedDto(carRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(ExceptionMessages.CAR_NOT_FOUND_BY_ID, id))));
    }

    @Override
    public Page<CarDto> getAllCars(Pageable pageable) {
        return carRepository
                .findAll(pageable)
                .map(carMapper::toDto);
    }

    @Override
    public CarDetailedDto addCar(CreateCarDto createCarDto) {
        Optional<Car> carFromBd = carRepository.findByModelBrandAndType(createCarDto.getModel(),
                createCarDto.getBrand(), createCarDto.getType());

        if (carFromBd.isPresent()) {
            throw new EntityAlreadyExistsException(
                    String.format(ExceptionMessages.CAR_ALREADY_EXISTS, createCarDto.getModel(),
                            createCarDto.getBrand(), createCarDto
                                    .getType()
                                    .name()));
        }

        return carMapper.toDetailedDto(carRepository.save(carMapper.toModel(createCarDto)));
    }

    @Override
    public CarDetailedDto updateCar(UpdateCarDto updateCarDto, Long id) {
        Car carFromBd = carRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format(ExceptionMessages.CAR_NOT_FOUND_BY_ID, id)));

        carMapper.updateCar(carFromBd, updateCarDto);
        return carMapper.toDetailedDto(carRepository.save(carFromBd));
    }

    @Override
    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }
}
