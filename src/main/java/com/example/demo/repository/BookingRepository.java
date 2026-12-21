package com.example.demo.repository;

import com.example.demo.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) " +
            "FROM Booking b " +
            "WHERE b.customer.id = :customerId " +
            "AND b.paymentStatus = com.example.demo.model.enums.PaymentStatus.PAID")
    BigDecimal calculateTotalSpent(@Param("customerId") Integer customerId);

    @Query("SELECT b " +
            "FROM Booking b " +
            "WHERE b.trip.id = :tripId")
    List<Booking> findByTripId(@Param("tripId") Integer tripId);

    List<Booking> findByCustomerId(Integer customer_id);


}
