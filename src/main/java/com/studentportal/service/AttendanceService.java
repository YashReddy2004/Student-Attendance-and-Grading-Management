package com.studentportal.service;

import com.studentportal.dto.AttendanceRequest;
import com.studentportal.dto.AttendanceResponse;
import com.studentportal.exception.ResourceNotFoundException;
import com.studentportal.model.Attendance;
import com.studentportal.model.Course;
import com.studentportal.model.Student;
import com.studentportal.repository.AttendanceRepository;
import com.studentportal.repository.CourseRepository;
import com.studentportal.repository.EnrollmentRepository;
import com.studentportal.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        Student student = findStudent(request.studentId());
        Course course = findCourse(request.courseId());
        ensureStudentIsEnrolled(student.getId(), course.getId());

        Attendance attendance = attendanceRepository
                .findByStudentIdAndCourseIdAndClassDate(student.getId(), course.getId(), request.classDate())
                .orElseGet(() -> new Attendance(student, course, request.classDate(), request.status(), request.remarks()));

        attendance.setStatus(request.status());
        attendance.setRemarks(request.remarks());
        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> listAttendance(Long studentId, Long courseId) {
        List<Attendance> attendanceRecords;
        if (studentId != null && courseId != null) {
            attendanceRecords = attendanceRepository.findByStudentIdAndCourseId(studentId, courseId);
        } else if (studentId != null) {
            attendanceRecords = attendanceRepository.findByStudentId(studentId);
        } else if (courseId != null) {
            attendanceRecords = attendanceRepository.findByCourseId(courseId);
        } else {
            attendanceRecords = attendanceRepository.findAll();
        }

        return attendanceRecords.stream()
                .map(this::toResponse)
                .toList();
    }

    private AttendanceResponse toResponse(Attendance attendance) {
        Student student = attendance.getStudent();
        Course course = attendance.getCourse();
        return new AttendanceResponse(
                attendance.getId(),
                student.getId(),
                student.getFullName(),
                course.getId(),
                course.getCourseCode(),
                attendance.getClassDate(),
                attendance.getStatus(),
                attendance.getRemarks()
        );
    }

    private void ensureStudentIsEnrolled(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalArgumentException("Student must be enrolled in the course before attendance can be marked");
        }
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }
}
