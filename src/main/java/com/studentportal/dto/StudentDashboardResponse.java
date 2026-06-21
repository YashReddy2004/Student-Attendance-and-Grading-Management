package com.studentportal.dto;

import java.util.List;

public record StudentDashboardResponse(
        Long studentId,
        String studentName,
        String rollNumber,
        String department,
        List<CourseReportResponse> courseReports
) {
}
