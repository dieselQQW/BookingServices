package com.example.demo.dto.response;

import com.example.demo.model.enums.BookingStatus;
import com.example.demo.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BookingResponse(
        Integer id,
        UUID bookingNumber,
        Integer customerId,
        Integer tripId,
        LocalDateTime bookingTime,
        BigDecimal totalPrice,
        BookingStatus status,
        PaymentStatus paymentStatus
) {}
