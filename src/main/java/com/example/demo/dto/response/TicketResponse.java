package com.example.demo.dto.response;

import com.example.demo.model.enums.TicketStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(
        Integer id,
        UUID ticketNumber,
        Integer bookingId,
        LocalDateTime issuedAt,
        TicketStatus status
) {}
