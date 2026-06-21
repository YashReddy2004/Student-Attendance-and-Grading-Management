package com.studentportal.dto;

import com.studentportal.model.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AttendanceRequest(
        @NotNull Long studentId,
        @NotNull Long courseId,
        @NotNull LocalDate classDate,
        @NotNull AttendanceStatus status,
        String remarks
) {
}
