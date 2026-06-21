package com.studentportal.controller;

import com.studentportal.dto.GradeRequest;
import com.studentportal.dto.GradeResponse;
import com.studentportal.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping
    public GradeResponse saveGrade(@Valid @RequestBody GradeRequest request) {
        return gradeService.saveGrade(request);
    }

    @GetMapping
    public List<GradeResponse> listGrades(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId
    ) {
        return gradeService.listGrades(studentId, courseId);
    }
}
