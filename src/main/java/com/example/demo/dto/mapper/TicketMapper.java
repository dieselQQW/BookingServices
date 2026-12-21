package com.example.demo.dto.mapper;

import com.example.demo.dto.response.TicketResponse;
import com.example.demo.model.Ticket;
import com.example.demo.model.Booking;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {
    public Ticket toEntity(Booking booking) {
        Ticket ticket = new Ticket();
        ticket.setBooking(booking);
        return ticket;
    }

    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getBooking().getId(),
                ticket.getIssuedAt(),
                ticket.getStatus()
        );
    }
}
