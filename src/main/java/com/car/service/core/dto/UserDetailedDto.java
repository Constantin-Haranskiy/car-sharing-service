package com.car.service.core.dto;

import com.car.service.core.model.Role;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class UserDetailedDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role.RoleName role;
}
