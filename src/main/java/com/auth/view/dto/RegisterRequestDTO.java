package com.auth.view.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * VIEW: Registration Request DTO
 * Encapsulates user registration data from the client.
 * Includes validation rules for input data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {

    @NotBlank(message = "First name is required test 123")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
//    @JsonProperty("first_name")
    private String firstName;

    @NotBlank(message = "Last name is required test 234")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
//    @JsonProperty("last_name")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}