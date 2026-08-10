package com.car.service.core.mapper;

import com.car.service.core.config.MapperConfig;
import com.car.service.core.dto.RentalDetailedDto;
import com.car.service.core.dto.RentalDto;
import com.car.service.core.dto.RentalRequestDto;
import com.car.service.core.model.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class, uses = CarMapper.class)
public interface RentalMapper {
    Rental toModel(RentalRequestDto requestDto);

    @Mapping(source = "car.id", target = "carId")
    RentalDto toDto(Rental rental);

    @Mapping(source = "car", target = "car", qualifiedByName = "carToCarDetailedDto")
    RentalDetailedDto toDetailedDto(Rental rental);
}
