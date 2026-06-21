package com.studentportal.service;

import com.studentportal.dto.GradeRequest;
import com.studentportal.dto.GradeResponse;
import com.studentportal.exception.ResourceNotFoundException;
import com.studentportal.model.Course;
import com.studentportal.model.Grade;
import com.studentportal.model.Student;
import com.studentportal.repository.CourseRepository;
import com.studentportal.repository.EnrollmentRepository;
import com.studentportal.repository.GradeRepository;
import com.studentportal.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public GradeService(
            GradeRepository gradeRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public GradeResponse saveGrade(GradeRequest request) {
        validateMarks(request.marksObtained(), request.maxMarks());
        Student student = findStudent(request.studentId());
        Course course = findCourse(request.courseId());
        ensureStudentIsEnrolled(student.getId(), course.getId());

        String gradeLetter = resolveGradeLetter(request);
        Grade grade = gradeRepository.findByStudentIdAndCourseId(student.getId(), course.getId())
                .orElseGet(() -> new Grade(
                        student,
                        course,
                        request.marksObtained(),
                        request.maxMarks(),
                        gradeLetter,
                        request.remarks(),
                        LocalDate.now()
                ));

        grade.setMarksObtained(request.marksObtained());
        grade.setMaxMarks(request.maxMarks());
        grade.setGradeLetter(gradeLetter);
        grade.setRemarks(request.remarks());
        grade.setGradedOn(LocalDate.now());
        return toResponse(gradeRepository.save(grade));
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> listGrades(Long studentId, Long courseId) {
        List<Grade> grades;
        if (studentId != null && courseId != null) {
            grades = gradeRepository.findByStudentIdAndCourseId(studentId, courseId)
                    .map(List::of)
                    .orElseGet(List::of);
        } else if (studentId != null) {
            grades = gradeRepository.findByStudentId(studentId);
        } else if (courseId != null) {
            grades = gradeRepository.findByCourseId(courseId);
        } else {
            grades = gradeRepository.findAll();
        }

        return grades.stream()
                .map(this::toResponse)
                .toList();
    }

    private GradeResponse toResponse(Grade grade) {
        Student student = grade.getStudent();
        Course course = grade.getCourse();
        return new GradeResponse(
                grade.getId(),
                student.getId(),
                student.getFullName(),
                course.getId(),
                course.getCourseCode(),
                grade.getMarksObtained(),
                grade.getMaxMarks(),
                grade.getGradeLetter(),
                grade.getRemarks(),
                grade.getGradedOn()
        );
    }

    private String resolveGradeLetter(GradeRequest request) {
        if (request.gradeLetter() != null && !request.gradeLetter().isBlank()) {
            return request.gradeLetter().trim().toUpperCase();
        }

        BigDecimal percentage = request.marksObtained()
                .multiply(BigDecimal.valueOf(100))
                .divide(request.maxMarks(), 2, RoundingMode.HALF_UP);
        double score = percentage.doubleValue();

        if (score >= 90) {
            return "A+";
        }
        if (score >= 80) {
            return "A";
        }
        if (score >= 70) {
            return "B";
        }
        if (score >= 60) {
            return "C";
        }
        if (score >= 50) {
            return "D";
        }
        return "F";
    }

    private void validateMarks(BigDecimal marksObtained, BigDecimal maxMarks) {
        if (marksObtained.compareTo(maxMarks) > 0) {
            throw new IllegalArgumentException("Marks obtained cannot be greater than maximum marks");
        }
    }

    private void ensureStudentIsEnrolled(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalArgumentException("Student must be enrolled in the course before grades can be added");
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
