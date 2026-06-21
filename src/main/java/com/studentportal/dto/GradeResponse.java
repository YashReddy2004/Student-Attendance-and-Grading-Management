package com.studentportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GradeResponse(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseCode,
        BigDecimal marksObtained,
        BigDecimal maxMarks,
        String gradeLetter,
        String remarks,
        LocalDate gradedOn
) {
}
