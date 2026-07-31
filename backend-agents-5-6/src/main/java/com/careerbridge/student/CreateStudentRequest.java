package com.careerbridge.student;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStudentRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    private String college;
    private String degree;
    private String branch;

    @Min(value = 2020, message = "Graduation year seems invalid")
    @Max(value = 2030, message = "Graduation year seems invalid")
    private Integer graduationYear;

    @NotBlank(message = "Target role is required")
    private String targetRole;
}
