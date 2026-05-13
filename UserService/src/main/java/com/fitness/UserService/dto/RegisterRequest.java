package com.fitness.UserService.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message="Email is required")
    @NotBlank(message="Invalid email format")
    private String email;

    @NotBlank(message="password is required")
    @Size(min=6,message ="Password must be of minimum 6 characters")
    private String password;

    private String keycloakId;

    private String firstName;
    private String lastName;
}
