package com.example.demo.dto.request;

import com.example.demo.model.enums.TrainType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TripRequest(
        @NotBlank @Size(max = 10) String tripNum,
        @NotNull TrainType trainType,
        @NotBlank @Size(max = 100) String departureCity,
        @NotBlank @Size(max = 100) String arrivalCity,
        @NotNull @Future LocalDateTime departureDate,
        @NotNull @Future LocalDateTime arrivalDate,
        @NotNull @Positive
        @Digits(integer = 10, fraction = 2) BigDecimal price
) {}
