
package com.tommy.flight_ops_service.service;

import com.tommy.payload.request.FlightScheduleRequest;
import com.tommy.payload.response.FlightScheduleResponse;

import java.util.List;

public interface FlightScheduleService {

    FlightScheduleResponse createFlightSchedule(
            Long airlineId,
            FlightScheduleRequest flightScheduleRequest
    ) throws Exception;

    FlightScheduleResponse getFlightScheduleById(
            Long id
    ) throws Exception;

    List<FlightScheduleResponse> getFlightScheduleByAirline(
            Long airlineId
    );

    FlightScheduleResponse updateFlightSchedule(
            Long id,
            FlightScheduleRequest request
    ) throws Exception;

    void deleteFlightSchedule(Long id) throws Exception;
}
