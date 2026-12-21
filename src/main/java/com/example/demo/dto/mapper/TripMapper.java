package com.example.demo.dto.mapper;

import com.example.demo.dto.request.TripRequest;
import com.example.demo.dto.response.TripResponse;
import com.example.demo.model.Trip;
import org.springframework.stereotype.Component;

@Component
public class TripMapper {
    public Trip toEntity(TripRequest request) {
        Trip trip = new Trip();
        updateEntity(trip, request);
        return trip;
    }

    public void updateEntity(Trip trip, TripRequest request) {
        trip.setTripNum(request.tripNum());
        trip.setTrainType(request.trainType());
        trip.setDepartureCity(request.departureCity());
        trip.setArrivalCity(request.arrivalCity());
        trip.setDepartureDate(request.departureDate());
        trip.setArrivalDate(request.arrivalDate());
        trip.setPrice(request.price());
    }

    public TripResponse toResponse(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getTripNum(),
                trip.getTrainType(),
                trip.getStatus(),
                trip.getDepartureCity(),
                trip.getArrivalCity(),
                trip.getDepartureDate(),
                trip.getArrivalDate(),
                trip.getPrice()
        );
    }
}
