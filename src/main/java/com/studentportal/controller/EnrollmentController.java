package com.studentportal.controller;

import com.studentportal.dto.EnrollmentRequest;
import com.studentportal.dto.EnrollmentResponse;
import com.studentportal.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<EnrollmentResponse> listEnrollments() {
        return enrollmentService.listEnrollments();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enrollStudent(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enrollStudent(request);
    }

    @GetMapping("/students/{studentId}")
    public List<EnrollmentResponse> listByStudent(@PathVariable Long studentId) {
        return enrollmentService.listByStudent(studentId);
    }

    @GetMapping("/courses/{courseId}")
    public List<EnrollmentResponse> listByCourse(@PathVariable Long courseId) {
        return enrollmentService.listByCourse(courseId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
    }
}
