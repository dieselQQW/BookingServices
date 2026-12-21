package com.example.demo.service;

import com.example.demo.dto.mapper.TicketMapper;
import com.example.demo.dto.request.TicketRequest;
import com.example.demo.dto.response.TicketResponse;
import com.example.demo.model.Booking;
import com.example.demo.model.Ticket;
import com.example.demo.model.enums.BookingStatus;
import com.example.demo.model.enums.PaymentStatus;
import com.example.demo.model.enums.TicketStatus;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository tickets;
    private final BookingRepository bookings;
    private final TicketMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public TicketResponse createTicket(TicketRequest request) {
        Booking booking = bookings.findById(request.bookingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Бронирование не найдено"));
        if (booking.getStatus() != BookingStatus.CONFIRMED || booking.getPaymentStatus() != PaymentStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Бронь должна быть оплачена и подтверждена");
        }
        if (tickets.existsByBookingId(booking.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Билет по этой брони уже выпускался");
        }
        Ticket ticket = mapper.toEntity(booking);
        return mapper.toResponse(tickets.saveAndFlush(ticket));
    }

    public List<TicketResponse> getAllTickets() {
        return tickets.findAll().stream().map(mapper::toResponse).toList();
    }

    public TicketResponse getTicketById(Integer id) {
        return tickets.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Билет не найден, ID " + id));
    }

    public TicketResponse findByTicketNumber(UUID number) {
        return tickets.findByTicketNumber(number).map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Билет с таким номером не найден"));
    }

    public List<TicketResponse> findTicketsByCustomer(Integer customerId) {
        return tickets.findTicketsByCustomer(customerId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public TicketResponse updateTicketStatus(Integer id, TicketStatus status) {
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажи новый статус билета");
        }
        Ticket ticket = entityManager.find(Ticket.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (ticket == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Билет не найден, ID " + id);
        }
        if (ticket.getStatus() == status) {
            return mapper.toResponse(ticket);
        }
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Изменить можно только активный билет");
        }
        if (status == TicketStatus.CANCELLED) {
            ticket.getBooking().setStatus(BookingStatus.CANCELLED);
        }
        ticket.setStatus(status);
        return mapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse cancelTicket(Integer id) {
        return updateTicketStatus(id, TicketStatus.CANCELLED);
    }
}
