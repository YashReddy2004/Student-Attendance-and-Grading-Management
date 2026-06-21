package com.studentportal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GradeRequest(
        @NotNull Long studentId,
        @NotNull Long courseId,
        @NotNull @DecimalMin("0.0") BigDecimal marksObtained,
        @NotNull @DecimalMin("1.0") BigDecimal maxMarks,
        String gradeLetter,
        String remarks
) {
}
