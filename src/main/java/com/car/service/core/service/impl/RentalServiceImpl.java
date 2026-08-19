package com.car.service.core.service.impl;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.exception.AuthorizationException;
import com.car.service.core.exception.EntityAlreadyExistsException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.ResourceUnavailableException;
import com.car.service.core.factory.NotificationMessageFactory;
import com.car.service.core.mapper.RentalMapper;
import com.car.service.core.model.Car;
import com.car.service.core.model.Rental;
import com.car.service.core.model.RentalSearchParameters;
import com.car.service.core.model.User;
import com.car.service.core.repository.CarRepository;
import com.car.service.core.repository.RentalRepository;
import com.car.service.core.repository.RentalSpecificationBuilder;
import com.car.service.core.service.NotificationService;
import com.car.service.core.service.RentalService;
import com.car.service.core.util.UserUtil;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RentalServiceImpl implements RentalService {
    private final RentalRepository rentalRepository;
    private final RentalMapper rentalMapper;
    private final CarRepository carRepository;
    private final UserUtil userUtil;
    private final RentalSpecificationBuilder rentalSpecificationBuilder;
    private final NotificationService notificationService;
    private final NotificationMessageFactory notificationMessageFactory;

    @Override
    public RentalDetailedDto startRental(Authentication authentication,
                                         RentalRequestDto requestDto) {
        User user = userUtil.getUserOrThrow(authentication);
        Optional<Rental> activeRentalByUserId =
                rentalRepository.findActiveRentalByUserId(user.getId());
        if (activeRentalByUserId.isPresent()) {
            throw new EntityAlreadyExistsException(
                    "User with id: " + user.getId() + " already has active rental with id: "
                            + activeRentalByUserId.get()
                            .getId());
        }

        Car carFromDb = carRepository.findAvailable(requestDto.getCarId())
                .orElseThrow(() -> {
                    if (!carRepository.existsById(requestDto.getCarId())) {
                        return new EntityNotFoundException(
                                "Car with id " + requestDto.getCarId() + " was not found");
                    }

                    return new ResourceUnavailableException("Car with id " + requestDto.getCarId()
                            + " is currently unavailable for rental");
                });

        carFromDb.decrementInventory();

        Rental rental = rentalMapper.toModel(requestDto);
        rental.setCar(carFromDb);
        rental.setUser(user);
        rental.setRentalDate(LocalDate.now());

        Rental savedRental = rentalRepository.save(rental);

        notificationService.sendNotification(
                notificationMessageFactory.buildNewRentalMessage(savedRental));

        return rentalMapper.toDetailedDto(savedRental);
    }

    @Override
    public RentalDetailedDto stopRental(Authentication authentication, Long id) {
        User user = userUtil.getUserOrThrow(authentication);
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Rental with id " + id + " does not exist"));

        if (!user.isManager() && !rental.getUser()
                .getId()
                .equals(user.getId())) {
            throw new EntityNotFoundException(
                    "User with id: " + user.getId() + " does not have rental with id: " + id);
        }

        if (rental.getActualReturnDate() != null) {
            throw new ResourceUnavailableException("Rental with id " + id + " is already ended");
        }

        rental.getCar()
                .incrementInventory();
        rental.setActualReturnDate(LocalDate.now());

        notificationService.sendNotification(
                notificationMessageFactory.buildStopRentalMessage(rental));

        return rentalMapper.toDetailedDto(rentalRepository.save(rental));
    }

    @Override
    public RentalDetailedDto getRental(Authentication authentication, Long id) {
        User user = userUtil.getUserOrThrow(authentication);
        if (!user.isManager()) {
            return rentalMapper.toDetailedDto(
                    rentalRepository.findRentalByIdAndUserId(id, user.getId())
                            .orElseThrow(() -> new EntityNotFoundException(
                                    "User with id: " + user.getId()
                                            + " does not have rental with id: " + id)));
        }

        return rentalMapper.toDetailedDto(rentalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Rental with id " + id + " does not exist")));
    }

    @Override
    public Page<RentalDto> getRentals(Authentication authentication, Pageable pageable,
                                      RentalSearchParameters searchParameters) {
        User user = userUtil.getUserOrThrow(authentication);
        if (!user.isManager()) {
            if (searchParameters.getUserId() != null && !searchParameters.getUserId()
                    .equals(user.getId())) {
                throw new AuthorizationException("User with id: " + user.getId()
                        + " does not have permission to view rentals for other users");
            }
            searchParameters.setUserId(user.getId());
        }
        return new PageImpl<>(
                rentalRepository.findAll(rentalSpecificationBuilder.build(searchParameters),
                                pageable)
                        .stream()
                        .map(rentalMapper::toDto)
                        .toList());
    }
}
