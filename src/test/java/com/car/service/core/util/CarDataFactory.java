package com.car.service.core.util;

import com.car.service.core.dto.CarDetailedDto;
import com.car.service.core.dto.CarDto;
import com.car.service.core.dto.CreateCarDto;
import com.car.service.core.dto.UpdateCarDto;
import com.car.service.core.model.Car;
import com.car.service.core.model.CarType;
import java.math.BigDecimal;
import java.util.Map;

public class CarDataFactory {
    public static final Long TOYOTA_CAMRY_CAR_ID = 1L;
    public static final Long HONDA_CRV_CAR_ID = 2L;
    public static final String CARS_URI = "/cars";
    public static Map<Long, Car> carMap = Map.of(
            TOYOTA_CAMRY_CAR_ID, toyotaCamryCar(),
            HONDA_CRV_CAR_ID, hondaCrvCar()
    );

    public static Car toyotaCamryCar() {
        Car car = new Car();
        car.setId(TOYOTA_CAMRY_CAR_ID);
        car.setModel("Camry");
        car.setBrand("Toyota");
        car.setType(CarType.SEDAN);
        car.setInventory(10);
        car.setDailyFee(BigDecimal.valueOf(5.99));
        return car;
    }

    public static CarDto toyotaCamryCarDto() {
        return toCarDto(toyotaCamryCar());
    }

    public static CarDetailedDto toyotaCamryCarDetailedDto() {
        return toCarDetailedDto(toyotaCamryCar());
    }

    public static Car hondaCrvCar() {
        Car car = new Car();
        car.setId(HONDA_CRV_CAR_ID);
        car.setModel("CR-V");
        car.setBrand("Honda");
        car.setType(CarType.SUV);
        car.setInventory(5);
        car.setDailyFee(BigDecimal.valueOf(5.99));
        return car;
    }

    public static CarDto hondaCrvCarDto() {
        return toCarDto(hondaCrvCar());
    }

    public static CarDetailedDto hondaCrvCarDetailedDto() {
        return toCarDetailedDto(hondaCrvCar());
    }

    public static CarDto toCarDto(Car car) {
        CarDto carDto = new CarDto();
        carDto.setId(car.getId());
        carDto.setModel(car.getModel());
        carDto.setInventory(car.getInventory());
        carDto.setDailyFee(car.getDailyFee());
        return carDto;
    }

    public static CarDetailedDto toCarDetailedDto(Car car) {
        CarDetailedDto carDetailedDto = new CarDetailedDto();
        carDetailedDto.setId(car.getId());
        carDetailedDto.setModel(car.getModel());
        carDetailedDto.setBrand(car.getBrand());
        carDetailedDto.setType(car.getType());
        carDetailedDto.setInventory(car.getInventory());
        carDetailedDto.setDailyFee(car.getDailyFee());
        return carDetailedDto;
    }

    public static CreateCarDto toCreateRequestDto(Car car) {
        CreateCarDto requestDto = new CreateCarDto();
        requestDto.setModel(car.getModel());
        requestDto.setBrand(car.getBrand());
        requestDto.setType(car.getType());
        requestDto.setInventory(car.getInventory());
        requestDto.setDailyFee(car.getDailyFee());
        return requestDto;
    }

    public static UpdateCarDto toUpdateRequestDto(Car car) {
        UpdateCarDto updateDto = new UpdateCarDto();
        updateDto.setModel(car.getModel());
        updateDto.setBrand(car.getBrand());
        updateDto.setType(car.getType());
        updateDto.setInventory(car.getInventory());
        updateDto.setDailyFee(car.getDailyFee());
        return updateDto;
    }

    public static Car carById(Long id) {
        return carMap.get(id);
    }
}