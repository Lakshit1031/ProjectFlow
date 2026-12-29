package com.hcl.people_service.dto;

import jakarta.validation.constraints.*;

public record AccountProfileRequest(

        @Size(max = 100,
                message = "Full name cannot exceed 100 characters")
        String fullName,

        @Size(max = 20,
                message = "Phone cannot exceed 20 characters")
        String phone,

        @Size(max = 100,
                message = "Location cannot exceed 100 characters")
        String location,

        @Size(max = 100,
                message = "Department cannot exceed 100 characters")
        String department,

        @Size(max = 100,
                message = "Designation cannot exceed 100 characters")
        String designation,

        @Size(max = 500,
                message = "Bio cannot exceed 500 characters")
        String bio,

        @Min(value = 0,
                message = "Experience cannot be negative")
        @Max(value = 70,
                message = "Experience cannot exceed 70 years")
        Integer experienceYears

) {
}