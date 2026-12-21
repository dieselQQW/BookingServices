package com.example.demo.service;

import com.example.demo.dto.mapper.BookingMapper;
import com.example.demo.dto.request.BookingRequest;
import com.example.demo.dto.request.TicketRequest;
import com.example.demo.dto.response.BookingResponse;
import com.example.demo.model.Booking;
import com.example.demo.model.Customer;
import com.example.demo.model.Trip;
import com.example.demo.model.enums.BookingStatus;
import com.example.demo.model.enums.PaymentStatus;
import com.example.demo.model.enums.TripStatus;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.TripRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final TripRepository trips;
    private final TicketService tickets;
    private final BookingMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        Customer customer = requireCustomer(request.customerId());
        Trip trip = availableTrip(request.tripId());
        Booking booking = mapper.toEntity(customer, trip, trip.getPrice());
        return mapper.toResponse(bookings.saveAndFlush(booking));
    }

    public BookingResponse getBookingById(Integer id) {
        return bookings.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Бронь не найдена, ID " + id));
    }

    public List<BookingResponse> getAllBookings() {
        return bookings.findAll().stream().map(mapper::toResponse).toList();
    }

    public List<BookingResponse> findByCustomerId(Integer customerId) {
        return bookings.findByCustomerId(customerId).stream().map(mapper::toResponse).toList();
    }

    public List<BookingResponse> findByTripId(Integer tripId) {
        return bookings.findByTripId(tripId).stream().map(mapper::toResponse).toList();
    }

    public BigDecimal calculateTotalSpent(Integer customerId) {
        requireCustomer(customerId);
        return bookings.findByCustomerId(customerId).stream()
                .filter(booking -> booking.getPaymentStatus() == PaymentStatus.PAID)
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public BookingResponse updateBooking(Integer id, BookingRequest request) {
        Booking booking = lockBooking(id);
        requirePending(booking);
        if (!booking.getCustomer().getId().equals(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нельзя менять владельца брони");
        }
        if (!booking.getTrip().getId().equals(request.tripId())) {
            Trip trip = availableTrip(request.tripId());
            booking.setTrip(trip);
            booking.setTotalPrice(trip.getPrice());
        }
        return mapper.toResponse(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Integer id) {
        return cancelPending(id, PaymentStatus.CANCELLED);
    }

    @Transactional
    public BookingResponse rejectPayment(Integer id) {
        return cancelPending(id, PaymentStatus.FAILED);
    }

    @Transactional
    public BookingResponse confirmBooking(Integer id) {
        Booking booking = lockBooking(id);
        if (booking.getStatus() == BookingStatus.CONFIRMED && booking.getPaymentStatus() == PaymentStatus.PAID) {
            return mapper.toResponse(booking);
        }
        requirePending(booking);
        checkAvailability(booking.getTrip());
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setStatus(BookingStatus.CONFIRMED);
        tickets.createTicket(new TicketRequest(id));
        return mapper.toResponse(booking);
    }

    private BookingResponse cancelPending(Integer id, PaymentStatus reason) {
        Booking booking = lockBooking(id);
        if (booking.getStatus() == BookingStatus.CANCELLED && booking.getPaymentStatus() == reason) {
            return mapper.toResponse(booking);
        }
        requirePending(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(reason);
        return mapper.toResponse(booking);
    }

    private Booking lockBooking(Integer id) {
        Booking booking = entityManager.find(Booking.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Бронь не найдена, ID " + id);
        }
        return booking;
    }

    private void requirePending(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT || booking.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Бронь уже оплачена или отменена");
        }
    }

    private Customer requireCustomer(Integer id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Покупатель не найден, ID " + id));
    }

    private Trip availableTrip(Integer id) {
        Trip trip = trips.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Рейс не найден, ID " + id));
        checkAvailability(trip);
        return trip;
    }

    private void checkAvailability(Trip trip) {
        if (trip.getStatus() != TripStatus.SCHEDULED || !trip.getDepartureDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Рейс недоступен для бронирования");
        }
    }
}
