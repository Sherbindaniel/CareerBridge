package com.careerbridge.student;

import com.careerbridge.common.exception.DuplicateResourceException;
import com.careerbridge.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentResponse create(CreateStudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Student with email " + request.getEmail() + " already exists");
        }

        StudentEntity entity = StudentEntity.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .college(request.getCollege())
                .degree(request.getDegree())
                .branch(request.getBranch())
                .graduationYear(request.getGraduationYear())
                .targetRole(request.getTargetRole())
                .build();

        StudentEntity saved = studentRepository.save(entity);
        log.info("Created student: {}", saved.getId());
        return StudentResponse.from(saved);
    }

    public StudentResponse getById(UUID studentId) {
        StudentEntity entity = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        return StudentResponse.from(entity);
    }

    public StudentEntity getEntityById(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
    }
}
