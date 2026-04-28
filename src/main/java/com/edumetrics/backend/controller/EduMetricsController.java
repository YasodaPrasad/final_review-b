package com.edumetrics.backend.controller;

import com.edumetrics.backend.model.Course;
import com.edumetrics.backend.model.Student;
import com.edumetrics.backend.repository.CourseRepository;
import com.edumetrics.backend.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173") 
public class EduMetricsController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        if ("teacher".equals(loginRequest.getRole()) && loginRequest.getEmail().contains("@school.edu")) {
            return ResponseEntity.ok(Map.of("message", "Login successful", "role", "teacher"));
        }

        Optional<Student> user = studentRepository.findByEmailAndPasswordAndRole(
                loginRequest.getEmail(), 
                loginRequest.getPassword(), 
                loginRequest.getRole()
        );

        if (user.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "message", "Login successful", 
                "role", user.get().getRole(),
                "id", user.get().getId()
            ));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @GetMapping("/students/{studentId}/courses")
    public ResponseEntity<List<Course>> getStudentCourses(@PathVariable String studentId) {
        return ResponseEntity.ok(courseRepository.findByStudentId(studentId));
    }
}