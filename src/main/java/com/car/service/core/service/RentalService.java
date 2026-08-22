package com.car.service.core.service;

import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.model.RentalSearchParameters;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface RentalService {
    RentalDetailedDto startRental(Authentication authentication, RentalRequestDto requestDto);

    RentalDetailedDto stopRental(Authentication authentication, Long id);

    RentalDetailedDto getRental(Authentication authentication, Long id);

    Page<RentalDto> getRentals(Authentication authentication, Pageable pageable,
                               RentalSearchParameters searchParameters);
}
