package com.car.service.core.dto;

import com.car.service.core.model.Role.RoleName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRoleRequestDto {
    @NotNull
    private RoleName role;
}
