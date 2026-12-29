package com.hcl.people_service.dto;

public record AccountProfileResponse(

        Long userId,
        String fullName,
        String phone,
        String location,
        String department,
        String designation,
        String bio,
        Integer experienceYears

) {
}