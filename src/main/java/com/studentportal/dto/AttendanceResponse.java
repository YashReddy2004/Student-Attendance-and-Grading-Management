package com.studentportal.dto;

import com.studentportal.model.AttendanceStatus;

import java.time.LocalDate;

public record AttendanceResponse(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseCode,
        LocalDate classDate,
        AttendanceStatus status,
        String remarks
) {
}
