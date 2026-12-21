package com.example.demo.dto.response;

import java.time.LocalDate;

public record CustomerResponse(
        Integer id,
        String firstName,
        String lastName,
        String patronymic,
        LocalDate birthDate,
        String email,
        String phoneNumber
) {}
