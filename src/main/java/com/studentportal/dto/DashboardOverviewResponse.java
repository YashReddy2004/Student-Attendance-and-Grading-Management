package com.studentportal.dto;

public record DashboardOverviewResponse(
        long totalStudents,
        long totalCourses,
        long totalEnrollments,
        long totalAttendanceRecords,
        long totalGradeRecords
) {
}
