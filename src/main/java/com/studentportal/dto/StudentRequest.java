package com.studentportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRequest(
        @NotBlank String fullName,
        @NotBlank String rollNumber,
        @NotBlank @Email String email,
        @NotBlank String department,
        @NotNull @Min(1) @Max(12) Integer semester
) {
}
