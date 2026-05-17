package com.kantus.kantusbackend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserDto {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotNull
    private Integer roleId;

    private Boolean status = true;

    @NotNull
    private Long employeeId;
}
