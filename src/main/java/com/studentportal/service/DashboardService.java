package com.studentportal.service;

import com.studentportal.dto.CourseReportResponse;
import com.studentportal.dto.DashboardOverviewResponse;
import com.studentportal.dto.StudentDashboardResponse;
import com.studentportal.exception.ResourceNotFoundException;
import com.studentportal.model.AttendanceStatus;
import com.studentportal.model.Course;
import com.studentportal.model.Enrollment;
import com.studentportal.model.Grade;
import com.studentportal.model.Student;
import com.studentportal.repository.AttendanceRepository;
import com.studentportal.repository.CourseRepository;
import com.studentportal.repository.EnrollmentRepository;
import com.studentportal.repository.GradeRepository;
import com.studentportal.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final GradeRepository gradeRepository;

    public DashboardService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            AttendanceRepository attendanceRepository,
            GradeRepository gradeRepository
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.gradeRepository = gradeRepository;
    }

    @Transactional(readOnly = true)
    public DashboardOverviewResponse getOverview() {
        return new DashboardOverviewResponse(
                studentRepository.count(),
                courseRepository.count(),
                enrollmentRepository.count(),
                attendanceRepository.count(),
                gradeRepository.count()
        );
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        List<CourseReportResponse> courseReports = enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::toCourseReport)
                .toList();

        return new StudentDashboardResponse(
                student.getId(),
                student.getFullName(),
                student.getRollNumber(),
                student.getDepartment(),
                courseReports
        );
    }

    private CourseReportResponse toCourseReport(Enrollment enrollment) {
        Course course = enrollment.getCourse();
        Long studentId = enrollment.getStudent().getId();
        Long courseId = course.getId();

        long totalClasses = attendanceRepository.countByStudentIdAndCourseId(studentId, courseId);
        long attendedClasses = attendanceRepository.countByStudentIdAndCourseIdAndStatusIn(
                studentId,
                courseId,
                List.of(AttendanceStatus.PRESENT, AttendanceStatus.LATE)
        );
        double attendancePercentage = totalClasses == 0 ? 0.0 : roundToTwoDecimals(attendedClasses * 100.0 / totalClasses);

        Optional<Grade> grade = gradeRepository.findByStudentIdAndCourseId(studentId, courseId);

        return new CourseReportResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                totalClasses,
                attendedClasses,
                attendancePercentage,
                grade.map(Grade::getMarksObtained).orElse(null),
                grade.map(Grade::getMaxMarks).orElse(null),
                grade.map(Grade::getGradeLetter).orElse(null)
        );
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
