
package com.tommy.flight_ops_service.service.impl;

import com.tommy.flight_ops_service.mapper.FlightInstanceMapper;
import com.tommy.flight_ops_service.model.Flight;
import com.tommy.flight_ops_service.model.FlightInstance;
import com.tommy.flight_ops_service.repository.FlightInstanceRepository;
import com.tommy.flight_ops_service.repository.FlightRepository;
import com.tommy.flight_ops_service.service.FlightInstanceService;
import com.tommy.payload.request.FlightInstanceRequest;
import com.tommy.payload.response.AircraftResponse;
import com.tommy.payload.response.AirlineResponse;
import com.tommy.payload.response.AirportResponse;
import com.tommy.payload.response.FlightInstanceResponse;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightInstanceServiceImpl implements FlightInstanceService {

    private final FlightRepository flightRepository;
    private final FlightInstanceRepository flightInstanceRepository;

    @Override
    public FlightInstanceResponse createFlightInstance(
            Long airlineId,
            FlightInstanceRequest request
    ) throws Exception {

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() ->
                        new Exception("Flight not found"));

        if (!flight.getAirlineId().equals(airlineId)) {
            throw new Exception("Flight does not belong to this airline");
        }

        // TODO: Replace this temporary aircraft data with service communication.
        AircraftResponse aircraft = AircraftResponse.builder()
                .id(flight.getAircraftId())
                .totalSeats(90)
                .build();

        FlightInstance flightInstance =
                FlightInstanceMapper.toEntity(request, flight);

        flightInstance.setAirlineId(airlineId);
        flightInstance.setTotalSeats(aircraft.getTotalSeats());
        flightInstance.setAvailableSeats(aircraft.getTotalSeats());

        FlightInstance saved = flightInstanceRepository.save(flightInstance);

        // TODO: Create seat instances.

        return convertToFlightInstanceResponse(saved);
    }

    @Override
    public FlightInstanceResponse getFlightInstanceById(Long id)
            throws Exception {

        FlightInstance flightInstance =
                flightInstanceRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception(
                                        "Flight instance not found with id: " + id
                                ));

        return convertToFlightInstanceResponse(flightInstance);
    }

    @Override
    public Page<FlightInstanceResponse> getByAirlineId(
            Long airlineId,
            Long departureAirportId,
            Long arrivalAirportId,
            Long flightId,
            LocalDate onDate,
            Pageable pageable
    ) {

        LocalDateTime start =
                onDate != null ? onDate.atStartOfDay() : null;

        LocalDateTime end =
                onDate != null ? onDate.plusDays(1).atStartOfDay() : null;

        Specification<FlightInstance> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    // Always filter by airline ID.
                    predicates.add(
                            criteriaBuilder.equal(
                                    root.get("airlineId"),
                                    airlineId
                            )
                    );

                    // Filter by departure airport.
                    if (departureAirportId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("departureAirportId"),
                                        departureAirportId
                                )
                        );
                    }

                    // Filter by arrival airport.
                    if (arrivalAirportId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("arrivalAirportId"),
                                        arrivalAirportId
                                )
                        );
                    }

                    // Filter by flight ID.
                    if (flightId != null) {
                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("flight").get("id"),
                                        flightId
                                )
                        );
                    }

                    // Filter by arrival date and time.
                    if (start != null) {
                        predicates.add(
                                criteriaBuilder.greaterThanOrEqualTo(
                                        root.<LocalDateTime>get("arrivalDateTime"),
                                        start
                                )
                        );
                    }

                    // Filter by departure date and time.
                    if (end != null) {
                        predicates.add(
                                criteriaBuilder.lessThan(
                                        root.<LocalDateTime>get("departureDateTime"),
                                        end
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        return flightInstanceRepository.findAll(
                specification,
                pageable
        ).map(this::convertToFlightInstanceResponse);
    }

    @Override
    public FlightInstanceResponse updateFlightInstance(
            Long id,
            FlightInstanceRequest request
    ) throws Exception {

        FlightInstance existing =
                flightInstanceRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception("Flight instance not found"));

        FlightInstanceMapper.updateEntity(request, existing);

        FlightInstance updated = flightInstanceRepository.save(existing);

        return convertToFlightInstanceResponse(updated);
    }

    @Override
    public void deleteFlightInstance(Long id) throws Exception {

        FlightInstance existing =
                flightInstanceRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception("Flight instance not found"));

        flightInstanceRepository.delete(existing);
    }

    private FlightInstanceResponse convertToFlightInstanceResponse(
            FlightInstance flightInstance
    ) {

        AirlineResponse airline = AirlineResponse.builder()
                .id(flightInstance.getAirlineId())
                .build();

        AirportResponse departureAirport = AirportResponse.builder()
                .id(flightInstance.getDepartureAirportId())
                .build();

        AirportResponse arrivalAirport = AirportResponse.builder()
                .id(flightInstance.getArrivalAirportId())
                .build();

        AircraftResponse aircraftResponse = AircraftResponse.builder()
                .id(flightInstance.getFlight().getAircraftId())
                .build();

        return FlightInstanceMapper.toResponse(
                flightInstance,
                aircraftResponse,
                airline,
                departureAirport,
                arrivalAirport
        );
    }
}
