package com.example.demo.repository;

import com.example.demo.model.Trip;
import com.example.demo.model.enums.TrainType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Integer> {
    @Query("SELECT t " +
            "FROM Trip t " +
            "WHERE t.departureCity = :departureCity " +
            "AND t.arrivalCity = :arrivalCity " +
            "AND t.departureDate >= :startDate " +
            "AND t.departureDate < :endDate " +
            "AND t.status = com.example.demo.model.enums.TripStatus.SCHEDULED " +
            "ORDER BY t.departureDate ASC")
    List<Trip> findAvailableTrips(
            @Param("departureCity") String departureCity,
            @Param("arrivalCity") String arrivalCity,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    List<Trip> findByTrainType(TrainType trainType);

    Optional<Trip> findByTripNumAndDepartureDate(
            String tripNum,
            LocalDateTime departureDate
    );
}
