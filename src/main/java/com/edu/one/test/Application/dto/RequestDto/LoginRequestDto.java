package com.edu.one.test.Application.dto.RequestDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {

    @NotBlank(message = "Email is required")
    private String usernameOrEmail;

    @NotBlank(message = "Password is required")
    private String password;
}
