package com.studentportal.service;

import com.studentportal.dto.CourseRequest;
import com.studentportal.exception.DuplicateResourceException;
import com.studentportal.exception.ResourceNotFoundException;
import com.studentportal.model.Course;
import com.studentportal.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<Course> listCourses() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Course getCourse(Long id) {
        return findCourse(id);
    }

    @Transactional
    public Course createCourse(CourseRequest request) {
        ensureUniqueCourseCode(request.courseCode(), null);

        Course course = new Course(
                request.courseCode(),
                request.title(),
                request.instructorName(),
                request.credits()
        );
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, CourseRequest request) {
        Course course = findCourse(id);
        ensureUniqueCourseCode(request.courseCode(), id);

        course.setCourseCode(request.courseCode());
        course.setTitle(request.title());
        course.setInstructorName(request.instructorName());
        course.setCredits(request.credits());
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourse(id);
        courseRepository.delete(course);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    private void ensureUniqueCourseCode(String courseCode, Long currentCourseId) {
        courseRepository.findByCourseCode(courseCode)
                .filter(course -> currentCourseId == null || !course.getId().equals(currentCourseId))
                .ifPresent(course -> {
                    throw new DuplicateResourceException("Course code already exists: " + courseCode);
                });
    }
}
