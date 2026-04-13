package com.edu.one.test.Domain.services;

import com.edu.one.test.Application.dto.responseDto.StudentResponseDto;
import com.edu.one.test.Domain.entities.Student;
import com.edu.one.test.Domain.exception.DuplicateResourceException;
import com.edu.one.test.Domain.exception.NotFoundException;
import com.edu.one.test.External.repositories.StudentRepository;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StudentService {

private final StudentRepository studentRepository;
private final ModelMapper modelMapper;

    //Get all student service
    public List<StudentResponseDto> getAllStudents() {
        List<Student> students = studentRepository.findAll();

        return students.stream()
                .map(student -> modelMapper.map(student, StudentResponseDto.class))
                .collect(Collectors.toList());
    }

    //Get student by id service
    public StudentResponseDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found for given id: " + id));

        return modelMapper.map(student, StudentResponseDto.class);
    }

    //Create student service
    public Student createStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateResourceException("Student", "email", student.getEmail());
        }

        if (studentRepository.existsByPhone(student.getPhone())) {
            throw new DuplicateResourceException("Student", "phone", student.getPhone());
        }

        return studentRepository.save(student);
    }

    //Update student service
    public Student updateStudent(Long id, Student student) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found for given id: " + id));

        if (!existingStudent.getEmail().equals(student.getEmail()) &&
                studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateResourceException("Student", "email", student.getEmail());
        }

        if (!existingStudent.getPhone().equals(student.getPhone()) &&
                studentRepository.existsByPhone(student.getPhone())) {
            throw new DuplicateResourceException("Student", "phone", student.getPhone());
        }

        existingStudent.setName(student.getName());
        existingStudent.setAddress(student.getAddress());
        existingStudent.setEmail(student.getEmail());
        existingStudent.setPhone(student.getPhone());

        return studentRepository.save(existingStudent);
    }

    //Delete student service
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new NotFoundException("Student not found for given id: " + id);
        }
        studentRepository.deleteById(id);
    }
}
