package com.example.demo.dto.response;

import com.example.demo.model.enums.TrainType;
import com.example.demo.model.enums.TripStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TripResponse(
        Integer id,
        String tripNum,
        TrainType trainType,
        TripStatus status,
        String departureCity,
        String arrivalCity,
        LocalDateTime departureDate,
        LocalDateTime arrivalDate,
        BigDecimal price
) {}
