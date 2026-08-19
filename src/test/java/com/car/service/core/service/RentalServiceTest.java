package com.car.service.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.exception.EntityAlreadyExistsException;
import com.car.service.core.exception.EntityNotFoundException;
import com.car.service.core.exception.ResourceUnavailableException;
import com.car.service.core.factory.NotificationMessageFactory;
import com.car.service.core.mapper.RentalMapper;
import com.car.service.core.model.Rental;
import com.car.service.core.model.RentalSearchParameters;
import com.car.service.core.model.User;
import com.car.service.core.repository.CarRepository;
import com.car.service.core.repository.RentalRepository;
import com.car.service.core.repository.RentalSpecificationBuilder;
import com.car.service.core.service.impl.RentalServiceImpl;
import com.car.service.core.util.RentalDataFactory;
import com.car.service.core.util.UserDataFactory;
import com.car.service.core.util.UserUtil;
import java.time.LocalDate;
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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
public class RentalServiceTest {
    private static final String ALREADY_HAS_ACTIVE_RENTAl_EXCEPTION = "User with id: %d already has active rental with id: %d";
    private static final String NOT_FOUND_CAR_EXCEPTION = "Car with id %d was not found";
    private static final String NOT_FOUND_RENTAL_EXCEPTION = "Rental with id %d does not exist";
    private static final String NOT_AVAILABLE_CAR_EXCEPTION = "Car with id %d is currently unavailable for rental";
    private static final String STOPED_RENTAL_EXCEPTION = "Rental with id %d is already ended";
    private static final String NOT_FOUND_RENTAL_FOR_USER = "User with id: %d does not have rental with id: %d";

    private Rental activeRental;
    private Rental returnedRental;
    private RentalDto activeRentalDto;
    private RentalDetailedDto activeRentalDetailedDto;
    private RentalRequestDto activeRentalRequestDto;

    private User defaultUser;
    private User anotherUser;
    
    @Mock
    private Authentication authentication;

    @InjectMocks
    private RentalServiceImpl rentalService;

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @Mock
    private CarRepository carRepository;

    @Mock
    private RentalMapper rentalMapper;

    @Mock
    private RentalSpecificationBuilder specificationBuilder;

    @Mock
    private UserUtil userUtil;

    @BeforeEach
    void setUp() {
        defaultUser = UserDataFactory.defaultUser();
        activeRental = RentalDataFactory.notReturnedRental();
        returnedRental =  RentalDataFactory.returnedOnTimeRental();
        activeRentalDto = RentalDataFactory.toRentalDto(activeRental);
        activeRentalRequestDto = RentalDataFactory.toRentalRequestDto(activeRental);
        activeRentalDetailedDto = RentalDataFactory.toRentalDetailedDto(activeRental);
        anotherUser = UserDataFactory.defaultUser();
        anotherUser.setId(3L);
    }

    @Test
    @DisplayName("Verify startRental() method works")
    public void startRental_WithValidAuthAndRequestDto_ReturnsRentalDetailedDto() {
        // GIVEN
        int inventoryBefore = activeRental.getCar().getInventory();
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findActiveRentalByUserId(defaultUser.getId())).thenReturn(
                Optional.empty());
        when(carRepository.findAvailable(activeRentalRequestDto.getCarId())).thenReturn(
                Optional.ofNullable(activeRental.getCar()));
        when(rentalRepository.save(activeRental)).thenReturn(activeRental);
        when(rentalMapper.toModel(activeRentalRequestDto)).thenReturn(activeRental);
        when(rentalMapper.toDetailedDto(activeRental)).thenReturn(activeRentalDetailedDto);
        when(notificationMessageFactory.buildNewRentalMessage(any())).thenReturn("");

        // WHEN
        RentalDetailedDto savedRental = rentalService.startRental(authentication,
                activeRentalRequestDto);

        // THEN
        assertEquals(savedRental, activeRentalDetailedDto);
        assertEquals(inventoryBefore - 1, activeRental.getCar().getInventory());
        verify(rentalMapper, times(1)).toModel(activeRentalRequestDto);
        verify(rentalMapper, times(1)).toDetailedDto(activeRental);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findActiveRentalByUserId(defaultUser.getId());
        verify(rentalRepository, times(1)).save(any());
        verify(carRepository, times(1)).findAvailable(activeRentalRequestDto.getCarId());
        verify(notificationService, times(1)).sendNotification(any());
        verify(notificationMessageFactory, times(1)).buildNewRentalMessage(any());
        verifyNoMoreInteractions(rentalMapper, userUtil, rentalRepository,
                carRepository, notificationService, notificationMessageFactory);
    }

    @Test
    @DisplayName("Verify startRental() method throws EntityAlreadyExistsException")
    public void startRental_WithActiveRental_ThrowsEntityAlreadyExistsException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findActiveRentalByUserId(defaultUser.getId())).thenReturn(
                Optional.ofNullable(activeRental));

        // WHEN
        Exception exception = assertThrows(EntityAlreadyExistsException.class,
                () -> rentalService.startRental(authentication, activeRentalRequestDto));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(ALREADY_HAS_ACTIVE_RENTAl_EXCEPTION, defaultUser.getId(), activeRental.getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findActiveRentalByUserId(defaultUser.getId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify startRental() method throws EntityAlreadyExistsException")
    public void startRental_WithNotValidCarId_ThrowsEntityAlreadyExistsException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findActiveRentalByUserId(defaultUser.getId())).thenReturn(
                Optional.empty());
        when(carRepository.findAvailable(activeRentalRequestDto.getCarId())).thenReturn(
                Optional.empty());
        when(carRepository.existsById(activeRentalRequestDto.getCarId())).thenReturn(false);

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> rentalService.startRental(authentication, activeRentalRequestDto));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_CAR_EXCEPTION, activeRental.getCar().getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findActiveRentalByUserId(defaultUser.getId());
        verify(carRepository, times(1)).existsById(activeRentalRequestDto.getCarId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify startRental() throws ResourceUnavailableException")
    public void startRental_WithNotAvailableCar_ThrowsResourceUnavailableException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findActiveRentalByUserId(defaultUser.getId())).thenReturn(
                Optional.empty());
        when(carRepository.findAvailable(activeRentalRequestDto.getCarId())).thenReturn(
                Optional.empty());
        when(carRepository.existsById(activeRentalRequestDto.getCarId())).thenReturn(true);

        // WHEN
        Exception exception = assertThrows(ResourceUnavailableException.class,
                () -> rentalService.startRental(authentication, activeRentalRequestDto));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_AVAILABLE_CAR_EXCEPTION, activeRental.getCar().getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findActiveRentalByUserId(defaultUser.getId());
        verify(carRepository, times(1)).existsById(activeRentalRequestDto.getCarId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify stopRental() method works")
    public void stopRental_WithValidAuthAndRentalId_ReturnsRentalDetailedDto() {
        // GIVEN
        int inventoryBefore = activeRental.getCar().getInventory();
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findById(activeRental.getId())).thenReturn(
                Optional.ofNullable(activeRental));
        when(rentalRepository.save(activeRental)).thenReturn(activeRental);
        when(rentalMapper.toDetailedDto(activeRental)).thenReturn(activeRentalDetailedDto);
        when(notificationMessageFactory.buildStopRentalMessage(any())).thenReturn("");

        // WHEN
        RentalDetailedDto savedRental = rentalService.stopRental(authentication, activeRental.getId());

        // THEN
        assertEquals(savedRental, activeRentalDetailedDto);
        assertEquals(inventoryBefore + 1, activeRental.getCar().getInventory());
        assertEquals(LocalDate.now(), activeRental.getActualReturnDate());
        verify(rentalMapper, times(1)).toDetailedDto(activeRental);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findById(activeRental.getId());
        verify(rentalRepository, times(1)).save(any());
        verify(notificationService, times(1)).sendNotification(any());
        verify(notificationMessageFactory, times(1)).buildStopRentalMessage(any());
        verifyNoMoreInteractions(rentalMapper, userUtil, rentalRepository,
                carRepository, notificationService, notificationMessageFactory);
    }

    @Test
    @DisplayName("Verify stopRental() method throws EntityNotFoundException")
    public void stopRental_WithNotValidRentalId_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findById(activeRental.getId())).thenReturn(
                Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> rentalService.stopRental(authentication, activeRental.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_RENTAL_EXCEPTION, activeRental.getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findById(activeRental.getId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify stopRental() method throws EntityNotFoundException")
    public void stopRental_WithAnotherUser_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(anotherUser);
        when(rentalRepository.findById(activeRental.getId())).thenReturn(
                Optional.ofNullable(activeRental));

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> rentalService.stopRental(authentication, activeRental.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_RENTAL_FOR_USER, anotherUser.getId(), activeRental.getId());

        // THEN
        assertThat(actualMessage).isEqualTo(expectedMessage);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findById(activeRental.getId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify stopRental() method throws ResourceUnavailableException")
    public void stopRental_WithStopedRental_ThrowsResourceUnavailableException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findById(returnedRental.getId())).thenReturn(
                Optional.ofNullable(returnedRental));

        // WHEN
        Exception exception = assertThrows(ResourceUnavailableException.class,
                () -> rentalService.stopRental(authentication, returnedRental.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(STOPED_RENTAL_EXCEPTION, returnedRental.getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findById(returnedRental.getId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify getRental() method works")
    public void getRental_WithValidAuthAndRentalId_ReturnsRentalDetailedDto() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(rentalRepository.findRentalByIdAndUserId(activeRental.getId(), defaultUser.getId()))
                .thenReturn(Optional.ofNullable(activeRental));
        when(rentalMapper.toDetailedDto(activeRental)).thenReturn(activeRentalDetailedDto);

        // WHEN
        RentalDetailedDto rentalFromDb = rentalService.getRental(authentication, activeRental.getId());

        // THEN
        assertEquals(rentalFromDb, activeRentalDetailedDto);
        verify(rentalMapper, times(1)).toDetailedDto(activeRental);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findRentalByIdAndUserId(activeRental.getId(), defaultUser.getId());
        verifyNoMoreInteractions(rentalMapper, userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify getRental() throws EntityNotFoundException")
    public void getRental_WithAnotherUser_ThrowsEntityNotFoundException() {
        // GIVEN
        when(userUtil.getUserOrThrow(authentication)).thenReturn(anotherUser);
        when(rentalRepository.findRentalByIdAndUserId(activeRental.getId(), anotherUser.getId()))
                .thenReturn(Optional.empty());

        // WHEN
        Exception exception = assertThrows(EntityNotFoundException.class,
                () -> rentalService.getRental(authentication, activeRental.getId()));
        String actualMessage = exception.getMessage();
        String expectedMessage =
                String.format(NOT_FOUND_RENTAL_FOR_USER, anotherUser.getId(), activeRental.getId());
        assertThat(actualMessage).isEqualTo(expectedMessage);

        // THEN
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(rentalRepository, times(1)).findRentalByIdAndUserId(activeRental.getId(), anotherUser.getId());
        verifyNoMoreInteractions(userUtil, rentalRepository);
    }

    @Test
    @DisplayName("Verify getRentals() method works")
    public void getRentals_WithValidAuthAndRentalId_ReturnsRentalDetailedDto() {
        // GIVEN
        Specification<Rental> specification = Specification.unrestricted();
        Pageable pageable = PageRequest.of(0, 10);
        List<Rental> rentals = List.of(activeRental);
        Page<Rental> rentalPage = new PageImpl<>(rentals, pageable, rentals.size());
        RentalSearchParameters searchParameters = new RentalSearchParameters();

        when(rentalRepository.findAll(specification, pageable)).thenReturn(rentalPage);
        when(rentalMapper.toDto(activeRental)).thenReturn(activeRentalDto);
        when(userUtil.getUserOrThrow(authentication)).thenReturn(defaultUser);
        when(specificationBuilder.build(any())).thenReturn(specification);

        // WHEN
        Page<RentalDto> actualPage = rentalService.getRentals(authentication, pageable, searchParameters);

        // THEN
        assertThat(actualPage).hasSize(rentals.size());
        assertThat(actualPage.getContent()
                .get(0)).isEqualTo(activeRentalDto);

        verify(rentalMapper, times(1)).toDto(activeRental);
        verify(rentalRepository, times(1)).findAll(specification, pageable);
        verify(userUtil, times(1)).getUserOrThrow(authentication);
        verify(specificationBuilder, times(1)).build(any());
        verifyNoMoreInteractions(carRepository, rentalMapper, userUtil, specificationBuilder);
    }
}
