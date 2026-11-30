package com.urbantech.smartcity360.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistrationForm {
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private String password;
    private String confirmPassword;
}