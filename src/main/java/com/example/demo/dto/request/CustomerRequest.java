package com.example.demo.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank @Size(max = 120) String firstName,
        @NotBlank @Size(max = 120) String lastName,
        @Size(max = 120) String patronymic,
        @NotNull @Past LocalDate birthDate,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 12)
        @Pattern(regexp = "[+]?[0-9]+") String phoneNumber
) {}
