package com.studentportal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @NotBlank String courseCode,
        @NotBlank String title,
        @NotBlank String instructorName,
        @NotNull @Min(1) @Max(10) Integer credits
) {
}
