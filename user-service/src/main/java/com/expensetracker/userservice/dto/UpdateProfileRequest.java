package com.expensetracker.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @NotBlank
    @Size(min = 2, max = 80)
    private String name;

    @Size(min = 3, max = 8)
    private String currency;
}
