
package com.tommy.flight_ops_service.service;

import com.tommy.enums.FlightStatus;
import com.tommy.payload.response.FlightResponse;
import com.tommy.payload.response.request.FlightRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlightService {

    FlightResponse createFlight(Long airlineId, FlightRequest flightRequest)
            throws Exception;

    Page<FlightResponse> getFlightByAirline(
            Long airlineId,
            Long departureAirportId,
            Long arrivalAirportId,
            Pageable pageable
    );

    FlightResponse getFlightById(Long id) throws Exception;

    FlightResponse updateFlight(Long id, FlightRequest flightRequest)
            throws Exception;

    FlightResponse changeStatus(Long id, FlightStatus status)
            throws Exception;

    void deleteFlight(Long airlineId, Long id) throws Exception;
}
