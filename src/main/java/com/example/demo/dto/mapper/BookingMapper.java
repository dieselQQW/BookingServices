package com.example.demo.dto.mapper;

import com.example.demo.dto.response.BookingResponse;
import com.example.demo.model.Booking;
import com.example.demo.model.Customer;
import com.example.demo.model.Trip;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class BookingMapper {
    public Booking toEntity(Customer customer, Trip trip, BigDecimal totalPrice) {
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setTrip(trip);
        booking.setTotalPrice(totalPrice);
        return booking;
    }

    public BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingNumber(),
                booking.getCustomer().getId(),
                booking.getTrip().getId(),
                booking.getBookingTime(),
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getPaymentStatus()
        );
    }
}
