package com.car.service.core.controller;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.model.RentalSearchParameters;
import com.car.service.core.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
@Tag(name = "Rental management", description = "Endpoints for managing rentals")
public class RentalController {
    private final RentalService rentalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Start rental", description = "Start rental")
    public RentalDetailedDto startRental(Authentication authentication,
                                         @RequestBody @Valid RentalRequestDto requestDto) {
        return rentalService.startRental(authentication, requestDto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get all rentals", description = "Get all rentals")
    public Page<RentalDto> getRentals(Authentication authentication, Pageable pageable,
                                      @RequestParam(name = "user_id", required = false) Long userId,
                                      @RequestParam(name = "is_active", required = false)
                                      Boolean isActive) {

        RentalSearchParameters searchParameters = new RentalSearchParameters();
        searchParameters.setUserId(userId);
        searchParameters.setIsActive(isActive);

        return rentalService.getRentals(authentication, pageable, searchParameters);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get rental", description = "Get rental by ID")
    public RentalDetailedDto getRental(Authentication authentication, @PathVariable Long id) {
        return rentalService.getRental(authentication, id);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Stop rental", description = "Stop rental")
    public RentalDetailedDto stopRental(Authentication authentication, @PathVariable Long id) {
        return rentalService.stopRental(authentication, id);
    }
}
