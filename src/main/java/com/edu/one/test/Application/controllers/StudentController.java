package com.edu.one.test.Application.controllers;

import com.edu.one.test.Application.dto.responseDto.StudentResponseDto;
import com.edu.one.test.Domain.entities.Student;
import com.edu.one.test.Domain.enums.RoleName;
import com.edu.one.test.Domain.services.StudentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.edu.one.test.Application.constants.RoleConstants.*;

@RestController
@RequestMapping("/api/students")
@AllArgsConstructor
public class StudentController {

    private final StudentService studentService;

    //Get all student controller
    @GetMapping
    @PreAuthorize(AUTHENTICATED)
    public ResponseEntity<List<StudentResponseDto>> getAllStudents() {
        List<StudentResponseDto> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(students);
    }

    //Get student by id controller
    @GetMapping("/{id}")
    @PreAuthorize(AUTHENTICATED)
    public ResponseEntity<StudentResponseDto> getStudentById(@PathVariable Long id) {
        StudentResponseDto student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    //Create student controller
    @PostMapping("/create-student")
    @PreAuthorize(ADMIN_OR_MODERATOR)
    public ResponseEntity<Student> addStudent(@Valid @RequestBody Student student) {
        Student createdStudent = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
    }

    //Update student controller
    @PutMapping("/update-student/{id}")
    @PreAuthorize(ADMIN_OR_MODERATOR)
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {
        Student updatedStudent = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updatedStudent);
    }

    //Delete student controller
    @DeleteMapping("/{id}")
    @PreAuthorize(ADMIN_ONLY)
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
