package com.studentportal.service;

import com.studentportal.dto.StudentRequest;
import com.studentportal.exception.DuplicateResourceException;
import com.studentportal.exception.ResourceNotFoundException;
import com.studentportal.model.Student;
import com.studentportal.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> listStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudent(Long id) {
        return findStudent(id);
    }

    @Transactional
    public Student createStudent(StudentRequest request) {
        ensureUniqueEmail(request.email(), null);
        ensureUniqueRollNumber(request.rollNumber(), null);

        Student student = new Student(
                request.fullName(),
                request.rollNumber(),
                request.email(),
                request.department(),
                request.semester()
        );
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);
        ensureUniqueEmail(request.email(), id);
        ensureUniqueRollNumber(request.rollNumber(), id);

        student.setFullName(request.fullName());
        student.setRollNumber(request.rollNumber());
        student.setEmail(request.email());
        student.setDepartment(request.department());
        student.setSemester(request.semester());
        return studentRepository.save(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private void ensureUniqueEmail(String email, Long currentStudentId) {
        studentRepository.findByEmail(email)
                .filter(student -> currentStudentId == null || !student.getId().equals(currentStudentId))
                .ifPresent(student -> {
                    throw new DuplicateResourceException("Email already exists: " + email);
                });
    }

    private void ensureUniqueRollNumber(String rollNumber, Long currentStudentId) {
        studentRepository.findByRollNumber(rollNumber)
                .filter(student -> currentStudentId == null || !student.getId().equals(currentStudentId))
                .ifPresent(student -> {
                    throw new DuplicateResourceException("Roll number already exists: " + rollNumber);
                });
    }
}
