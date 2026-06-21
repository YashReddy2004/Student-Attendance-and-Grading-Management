package com.studentportal.dto;

import java.math.BigDecimal;

public record CourseReportResponse(
        Long courseId,
        String courseCode,
        String courseTitle,
        long totalClasses,
        long attendedClasses,
        double attendancePercentage,
        BigDecimal marksObtained,
        BigDecimal maxMarks,
        String gradeLetter
) {
}
