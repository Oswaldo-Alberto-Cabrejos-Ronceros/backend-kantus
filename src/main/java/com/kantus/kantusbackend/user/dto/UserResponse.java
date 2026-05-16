package com.kantus.kantusbackend.user.dto;

import com.kantus.kantusbackend.user.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Integer id;
    private String email;
    private UserRole role;
    private Boolean status;
    private Integer personId;
    private String personName;
    private String personLastname;
}