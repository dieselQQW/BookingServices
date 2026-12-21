package com.example.demo.repository;

import com.example.demo.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Репозиторий для работы с билетами
public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    Optional<Ticket> findByTicketNumber(UUID ticketNumber);

    boolean existsByBookingId(Integer bookingId);

    @Query("SELECT t " +
            "FROM Ticket t " +
            "JOIN t.booking b " +
            "JOIN b.customer c " +
            "WHERE c.id = :customerId " +
            "ORDER BY t.issuedAt DESC")
    List<Ticket> findTicketsByCustomer(
            @Param("customerId") Integer customerId
    );
}
