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
@Tag(name = "Rental management", description = "Endpoints for managing car rentals")
public class RentalController {
    private final RentalService rentalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Start rental", description = "Starts a new rental for the authenticated"
            + " user and reserves a car")
    public RentalDetailedDto startRental(Authentication authentication,
                                         @RequestBody @Valid RentalRequestDto requestDto) {
        return rentalService.startRental(authentication, requestDto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Get rentals", description =
            "Returns a paginated list of rentals, optionally filtered by user id "
                    + "and active status")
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
    @Operation(summary = "Get rental by id", description = "Returns detailed information about a "
            + "single rental by its id")
    public RentalDetailedDto getRental(Authentication authentication, @PathVariable Long id) {
        return rentalService.getRental(authentication, id);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    @Operation(summary = "Return rental", description = "Marks a rental as returned and releases "
            + "the reserved car")
    public RentalDetailedDto stopRental(Authentication authentication, @PathVariable Long id) {
        return rentalService.stopRental(authentication, id);
    }
}
