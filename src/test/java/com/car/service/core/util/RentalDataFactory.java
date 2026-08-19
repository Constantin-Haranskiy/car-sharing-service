package com.car.service.core.util;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.model.Car;
import com.car.service.core.model.Rental;
import com.car.service.core.model.User;
import java.time.LocalDate;

public class RentalDataFactory {
    public static final Long ACTIVE_RETURNED_ON_TIME_RENTAL_ID = 1L;
    public static final Long NOT_RETURNED_RENTAL_ID = 2L;
    public static final String RENTALS_URI = "/rentals";
    public static final String STOP_RENTAL_URI_TEMPLATE = RENTALS_URI + "/%d/return";
    private static final Car defaultCar = CarDataFactory.toyotaCamryCar();
    private static final User defaultUser = UserDataFactory.defaultUser();

    public static Rental returnedOnTimeRental() {
        Rental rental = new Rental();
        rental.setId(ACTIVE_RETURNED_ON_TIME_RENTAL_ID);
        rental.setRentalDate(LocalDate.of(2026, 1, 2));
        rental.setReturnDate(LocalDate.of(2026, 1, 3));
        rental.setActualReturnDate(LocalDate.of(2026, 1, 3));
        rental.setCar(defaultCar);
        rental.setUser(defaultUser);
        return rental;
    }

    public static RentalDto returnedOnTimeRentalDto() {
        return toRentalDto(returnedOnTimeRental());
    }

    public static RentalDetailedDto returnedOnTimeRentalDetailedDto() {
        return toRentalDetailedDto(returnedOnTimeRental());
    }

    public static Rental notReturnedRental() {
        Rental rental = new Rental();
        rental.setId(NOT_RETURNED_RENTAL_ID);
        rental.setRentalDate(LocalDate.of(2026, 1, 8));
        rental.setReturnDate(LocalDate.of(2026, 1, 10));
        rental.setActualReturnDate(null);
        rental.setCar(CarDataFactory.toyotaCamryCar());
        rental.setUser(UserDataFactory.defaultUser());
        return rental;
    }

    public static RentalDto notReturnedRentalDto() {
        return toRentalDto(notReturnedRental());
    }

    public static RentalDetailedDto notReturnedRentalDetailedDto() {
        return toRentalDetailedDto(notReturnedRental());
    }

    public static RentalDto toRentalDto(Rental rental) {
        RentalDto rentalDto = new RentalDto();
        rentalDto.setId(rental.getId());
        rentalDto.setRentalDate(rental.getRentalDate());
        rentalDto.setReturnDate(rental.getReturnDate());
        rentalDto.setActualReturnDate(rental.getActualReturnDate());
        rentalDto.setCarId(rental
                .getCar()
                .getId());
        return rentalDto;
    }

    public static RentalDetailedDto toRentalDetailedDto(Rental rental) {
        RentalDetailedDto rentalDetailedDto = new RentalDetailedDto();
        rentalDetailedDto.setId(rental.getId());
        rentalDetailedDto.setRentalDate(rental.getRentalDate());
        rentalDetailedDto.setReturnDate(rental.getReturnDate());
        rentalDetailedDto.setActualReturnDate(rental.getActualReturnDate());
        rentalDetailedDto.setCar(CarDataFactory.toCarDetailedDto(rental.getCar()));
        return rentalDetailedDto;
    }

    public static RentalDetailedDto rentalDetailedDtoFromRequest(RentalRequestDto requestDto) {
        RentalDetailedDto rentalDetailedDto = new RentalDetailedDto();
        rentalDetailedDto.setRentalDate(LocalDate.now());
        rentalDetailedDto.setReturnDate(requestDto.getReturnDate());
        rentalDetailedDto.setCar(
                CarDataFactory.toCarDetailedDto(CarDataFactory.carById(requestDto.getCarId())));
        rentalDetailedDto
                .getCar()
                .setInventory(rentalDetailedDto
                        .getCar()
                        .getInventory() - 1);
        return rentalDetailedDto;
    }

    public static RentalRequestDto toRentalRequestDto(Rental rental) {
        RentalRequestDto requestDto = new RentalRequestDto();
        requestDto.setReturnDate(LocalDate
                .now()
                .plusDays(1));
        requestDto.setCarId(rental
                .getCar()
                .getId());
        return requestDto;
    }
}