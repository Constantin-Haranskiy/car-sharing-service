package com.car.service.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import com.car.service.core.exception.EntityAlreadyExistsException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.mapper.CarMapper;
import com.car.service.core.model.Car;
import com.car.service.core.repository.CarRepository;
import com.car.service.core.service.impl.CarServiceImpl;
import com.car.service.core.util.CarDataFactory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
public class CarServiceTest {
    private static final String NOT_FOUND_CATEGORY_EXCEPTION_MESSAGE =
            "Not found car with id: %d";
    private static final String ENTITY_ALREADY_EXISTS_EXCEPTION_MESSAGE =
            "Car with properties model: %s, brand: %s, type: %s is already exists";

    private static Car defaultCar;
    private static CarDto defaultCarDto;
    private static CreateCarDto defaultCreateDto;
    private static CarDetailedDto defaultDetailedDto;
    private static UpdateCarDto defaultUpdateDto;

    @InjectMocks
    private CarServiceImpl carService;

    @Mock
    private CarRepository carRepository;

    @Mock
    private CarMapper carMapper;

    @BeforeEach
    void setUp() {
        defaultCar = CarDataFactory.toyotaCamryCar();
        defaultCreateDto = CarDataFactory.toCreateRequestDto(defaultCar);
        defaultCarDto = CarDataFactory.toCarDto(defaultCar);
        defaultDetailedDto = CarDataFactory.toCarDetailedDto(defaultCar);
        defaultUpdateDto = CarDataFactory.toUpdateRequestDto(defaultCar);
    }

    @Test
    @DisplayName("Verify addCar() method works")
    public void addCar_WithValidCreateCarDto_ReturnsCarDetailedDto() {
        // GIVEN
        when(carRepository.findByModelBrandAndType(any(),any(),any())).thenReturn(Optional.empty());
        when(carMapper.toModel(defaultCreateDto)).thenReturn(defaultCar);
        when(carRepository.save(defaultCar)).thenReturn(defaultCar);
        when(carMapper.toDetailedDto(defaultCar)).thenReturn(defaultDetailedDto);

        // WHEN
        CarDetailedDto savedCar = carService.addCar(defaultCreateDto);

        // THEN
        assertEquals(savedCar, defaultDetailedDto);
        verify(carMapper, times(1)).toModel(defaultCreateDto);
        verify(carMapper, times(1)).toDetailedDto(defaultCar);
        verify(carRepository, times(1)).save(defaultCar);
        verify(carRepository, times(1)).findByModelBrandAndType(any(),any(),any());
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify addCar() method throws error")
    public void addCar_WithRepeatedCreateCarDto_ThrowsEntityAlreadyExistsException() {
        // GIVEN
        when(carRepository.findByModelBrandAndType(
                defaultCar.getModel(),
                defaultCar.getBrand(),
                defaultCar.getType()))
                .thenReturn(Optional.of(defaultCar));
        // WHEN
        Exception exception = assertThrows(EntityAlreadyExistsException.class,
                () -> carService.addCar(defaultCreateDto));

        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(ENTITY_ALREADY_EXISTS_EXCEPTION_MESSAGE, defaultCar.getModel(), defaultCar.getBrand(), defaultCar.getType().name());

        // THEN
        assertEquals(expectedMessage, actualMessage);
        verify(carRepository, times(1)).findByModelBrandAndType(
                defaultCar.getModel(),
                defaultCar.getBrand(),
                defaultCar.getType());
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify getAllCars() method works")
    public void getAllCars_WithValidPageable_ReturnsAllCars() {
        // GIVEN
        Pageable pageable = PageRequest.of(0, 10);
        List<Car> cars = List.of(defaultCar);
        Page<Car> carPage = new PageImpl<>(cars, pageable, cars.size());

        when(carRepository.findAll(pageable)).thenReturn(carPage);
        when(carMapper.toDto(defaultCar)).thenReturn(defaultCarDto);

        // WHEN
        Page<CarDto> actualCategories = carService.getAllCars(pageable);

        // THEN
        assertThat(actualCategories).hasSize(cars.size());
        assertThat(actualCategories.getContent()
                .get(0)).isEqualTo(defaultCarDto);

        verify(carMapper, times(1)).toDto(defaultCar);
        verify(carRepository, times(1)).findAll(pageable);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify findById() method works")
    public void getCarById_WithValidId_ReturnsCarDto() {
        // GIVEN
        when(carRepository.findById(defaultCar.getId())).thenReturn(Optional.of(defaultCar));
        when(carMapper.toDetailedDto(defaultCar)).thenReturn(defaultDetailedDto);

        // WHEN
        CarDetailedDto actualCarDto = carService.getCarById(defaultCar.getId());

        // THEN
        assertEquals(actualCarDto, defaultDetailedDto);

        verify(carMapper, times(1)).toDetailedDto(defaultCar);
        verify(carRepository, times(1)).findById(defaultCar.getId());
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify findById() method throws error")
    public void findById_WithNotValidId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(carRepository.findById(defaultCar.getId())).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> carService.getCarById(defaultCar.getId()));

        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_CATEGORY_EXCEPTION_MESSAGE, defaultCar.getId());
        assertEquals(expectedMessage, actualMessage);


        verify(carRepository, times(1)).findById(defaultCar.getId());
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify updateCar() method works")
    public void updateCar_WithValidCarIdAndUpdateDto_ReturnsCarDetailedDto() {
        // GIVEN
        when(carRepository.findById(defaultCar.getId())).thenReturn(Optional.of(defaultCar));
        doNothing().when(carMapper)
                .updateCar(defaultCar, defaultUpdateDto);
        when(carRepository.save(defaultCar)).thenReturn(defaultCar);
        when(carMapper.toDetailedDto(defaultCar)).thenReturn(defaultDetailedDto);

        // WHEN
        CarDetailedDto updatedCar = carService.updateCar(defaultUpdateDto, defaultCar.getId());

        // THEN
        assertEquals(updatedCar, defaultDetailedDto);
        verify(carMapper, times(1)).updateCar(defaultCar, defaultUpdateDto);
        verify(carMapper, times(1)).toDetailedDto(defaultCar);
        verify(carRepository, times(1)).findById(defaultCar.getId());
        verify(carRepository, times(1)).save(defaultCar);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify update() method throws exception")
    public void update_WithNotValidCATEGORY_ID_ThrowsEntityNotFoundException() {
        // GIVEN
        when(carRepository.findById(defaultCar.getId())).thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> carService.updateCar(defaultUpdateDto, defaultCar.getId()));

        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_CATEGORY_EXCEPTION_MESSAGE, defaultCar.getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        verify(carRepository, times(1)).findById(defaultCar.getId());
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    @DisplayName("Verify delete() method works")
    public void delete_WithValidId_DeletesCarAndRelations() {
        // GIVEN
        doNothing().when(carRepository)
                .deleteById(defaultCar.getId());

        // WHEN
        carService.deleteCar(defaultCar.getId());

        // THEN
        verify(carRepository, times(1)).deleteById(defaultCar.getId());
        verifyNoMoreInteractions(carRepository, carMapper);
    }
}
