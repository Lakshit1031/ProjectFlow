package com.hcl.people_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccountAvatarRequest(

        @NotBlank(message = "Image is required")
        @Size(max = 175000,
                message = "Profile picture is too large")
        String image

) {
}