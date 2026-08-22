package com.car.service.core.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class UserDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
}
