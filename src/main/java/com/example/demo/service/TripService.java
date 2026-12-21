package com.example.demo.service;

import com.example.demo.dto.mapper.TripMapper;
import com.example.demo.dto.request.TripRequest;
import com.example.demo.dto.response.TripResponse;
import com.example.demo.model.Trip;
import com.example.demo.model.enums.TrainType;
import com.example.demo.model.enums.TripStatus;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.TripRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository trips;
    private final BookingRepository bookings;
    private final TripMapper mapper;

    @Transactional
    public TripResponse createTrip(TripRequest request) {
        checkTrip(request, null);
        Trip trip = mapper.toEntity(request);
        normalizeCities(trip);
        return mapper.toResponse(trips.save(trip));
    }

    public List<TripResponse> getAllTrips() {
        return trips.findAll().stream().map(mapper::toResponse).toList();
    }

    public TripResponse getTripById(Integer id) {
        return mapper.toResponse(requireTrip(id));
    }

    public List<TripResponse> findByTrainType(TrainType type) {
        return trips.findByTrainType(type).stream().map(mapper::toResponse).toList();
    }

    public List<TripResponse> findAvailableTrips(String from, String to, LocalDate date) {
        return findAvailableTrips(from, to, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    public List<TripResponse> findAvailableTrips(String from, String to, LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Начало периода должно быть раньше конца");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!end.isAfter(now)) {
            return List.of();
        }
        Trip route = new Trip();
        route.setDepartureCity(from.strip());
        route.setArrivalCity(to.strip());
        route.setStatus(TripStatus.SCHEDULED);
        Sort order = Sort.by("departureDate").ascending();
        return trips.findAll(Example.of(route), order).stream()
                .filter(trip -> trip.getDepartureDate().isAfter(now))
                .filter(trip -> !trip.getDepartureDate().isBefore(start))
                .filter(trip -> trip.getDepartureDate().isBefore(end))
                .map(mapper::toResponse).toList();
    }

    @Transactional
    public TripResponse updateTrip(Integer id, TripRequest request) {
        Trip trip = requireTrip(id);
        if (trip.getStatus() != TripStatus.SCHEDULED || !trip.getDepartureDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Изменить можно только предстоящий рейс");
        }
        checkTrip(request, id);
        mapper.updateEntity(trip, request);
        normalizeCities(trip);
        return mapper.toResponse(trip);
    }

    @Transactional
    public void deleteTrip(Integer id) {
        Trip trip = requireTrip(id);
        if (!bookings.findByTripId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "На рейс есть бронирования");
        }
        trips.delete(trip);
    }

    private Trip requireTrip(Integer id) {
        return trips.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Рейс не найден, ID " + id));
    }

    private void normalizeCities(Trip trip) {
        trip.setDepartureCity(trip.getDepartureCity().strip());
        trip.setArrivalCity(trip.getArrivalCity().strip());
    }

    private void checkTrip(TripRequest request, Integer currentId) {
        if (request.departureCity().strip().equalsIgnoreCase(request.arrivalCity().strip())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Города отправления и прибытия совпадают");
        }
        if (!request.departureDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отправление должно быть в будущем");
        }
        if (!request.arrivalDate().isAfter(request.departureDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Прибытие должно быть позже отправления");
        }
        boolean duplicate = trips.findByTripNumAndDepartureDate(request.tripNum(), request.departureDate())
                .filter(found -> !found.getId().equals(currentId)).isPresent();
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Рейс с таким номером и временем отправления уже существует");
        }
    }
}
