package com.example.demo.dto.request;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequest(
        @NotNull @Positive Integer customerId,
        @NotNull @Positive Integer tripId
) {}
