package com.campus.controller;

import com.campus.entity.Student;
import com.campus.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public Student profile(Authentication authentication) {
        return repository.findByUserEmail(authentication.getName())
                .orElseThrow(() -> new java.util.NoSuchElementException("Student profile not found"));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public Student update(Authentication authentication, @Valid @RequestBody Student input) {
        Student student = profile(authentication);
        student.setFullName(input.getFullName().trim());
        student.setDepartment(input.getDepartment() == null || input.getDepartment().isBlank()
                ? null : input.getDepartment().trim());
        student.setYear(input.getYear() == null || input.getYear().isBlank()
                ? null : input.getYear().trim());
        student.setPhone(input.getPhone() == null || input.getPhone().isBlank()
                ? null : input.getPhone().trim());
        return repository.save(student);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Student> all() {
        return repository.findAll();
    }
}
