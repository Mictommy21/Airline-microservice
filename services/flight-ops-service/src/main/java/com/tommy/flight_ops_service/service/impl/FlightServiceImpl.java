
package com.tommy.flight_ops_service.service.impl;

import com.tommy.enums.FlightStatus;
import com.tommy.flight_ops_service.mapper.FlightMapper;
import com.tommy.flight_ops_service.model.Flight;
import com.tommy.flight_ops_service.repository.FlightRepository;
import com.tommy.flight_ops_service.service.FlightService;
import com.tommy.payload.response.AircraftResponse;
import com.tommy.payload.response.AirlineResponse;
import com.tommy.payload.response.AirportResponse;
import com.tommy.payload.response.FlightResponse;
import com.tommy.payload.response.request.FlightRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    @Override
    public FlightResponse createFlight(
            Long airlineId,
            FlightRequest flightRequest
    ) throws Exception {

        if (flightRepository.existsByFlightNumber(
                flightRequest.getFlightNumber())) {

            throw new Exception("Flight number already exists");
        }

        Flight flight = FlightMapper.toEntity(flightRequest);
        flight.setAirlineId(airlineId);

        Flight saved = flightRepository.save(flight);

        return convertToFlightResponse(saved);
    }

    @Override
    public Page<FlightResponse> getFlightByAirline(
            Long airlineId,
            Long departureAirportId,
            Long arrivalAirportId,
            Pageable pageable
    ) {

        return flightRepository.findByAirlineId(
                airlineId,
                departureAirportId,
                arrivalAirportId,
                pageable
        ).map(this::convertToFlightResponse);
    }

    @Override
    public FlightResponse getFlightById(Long id) throws Exception {

        Flight flight = flightRepository.findById(id)
                .orElseThrow(() ->
                        new Exception("Flight not found with id: " + id));

        return convertToFlightResponse(flight);
    }

    @Override
    public FlightResponse updateFlight(
            Long id,
            FlightRequest flightRequest
    ) throws Exception {

        Flight existing = flightRepository.findById(id)
                .orElseThrow(() ->
                        new Exception("Flight not found with id: " + id));

        if (flightRequest.getFlightNumber() != null &&
                flightRepository.existsByFlightNumberAndIdNot(
                        flightRequest.getFlightNumber(), id)) {

            throw new Exception("Flight number already exists");
        }

        FlightMapper.updateEntity(flightRequest, existing);

        Flight updated = flightRepository.save(existing);

        return convertToFlightResponse(updated);
    }

    @Override
    public FlightResponse changeStatus(
            Long id,
            FlightStatus status
    ) throws Exception {

        Flight existing = flightRepository.findById(id)
                .orElseThrow(() ->
                        new Exception("Flight not found with id: " + id));

        existing.setStatus(status);

        Flight updated = flightRepository.save(existing);

        return convertToFlightResponse(updated);
    }

    @Override
    public void deleteFlight(Long airlineId, Long id) throws Exception {

        Flight existing = flightRepository.findById(id)
                .orElseThrow(() ->
                        new Exception("Flight not found with id: " + id));

        if (!existing.getAirlineId().equals(airlineId)) {
            throw new Exception("You are not allowed to delete this flight");
        }

        flightRepository.delete(existing);
    }

    private FlightResponse convertToFlightResponse(Flight flight) {

        AircraftResponse aircraft = AircraftResponse.builder()
                .build();

        AirlineResponse airline = AirlineResponse.builder()
                .id(flight.getAirlineId())
                .build();

        AirportResponse departureAirport = AirportResponse.builder()
                .id(flight.getDepartureAirportId())
                .build();

        AirportResponse arrivalAirport = AirportResponse.builder()
                .id(flight.getArrivalAirportId())
                .build();

        return FlightMapper.toResponse(
                flight,
                aircraft,
                airline,
                departureAirport,
                arrivalAirport
        );
    }
}
