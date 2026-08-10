package com.car.service.core.mapper;

import com.car.service.core.config.MapperConfig;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface PaymentMapper {
    @Mapping(source = "rental.id", target = "rentalId")
    PaymentDto toDto(Payment payment);
}
