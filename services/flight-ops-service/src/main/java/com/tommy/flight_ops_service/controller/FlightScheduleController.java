
package com.tommy.flight_ops_service.controller;

import com.tommy.flight_ops_service.service.FlightScheduleService;
import com.tommy.payload.request.FlightScheduleRequest;
import com.tommy.payload.response.ApiResponse;
import com.tommy.payload.response.FlightScheduleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/flight-schedules")
public class FlightScheduleController {

    private final FlightScheduleService flightScheduleService;

    @PostMapping
    public ResponseEntity<FlightScheduleResponse> createFlightSchedule(
            @RequestHeader("X-Airline-Id") Long airlineId,
            @Valid @RequestBody FlightScheduleRequest flightScheduleRequest
    ) throws Exception {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flightScheduleService.createFlightSchedule(
                        airlineId,
                        flightScheduleRequest
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightScheduleResponse> getFlightScheduleById(
            @PathVariable Long id
    ) throws Exception {

        return ResponseEntity.ok(
                flightScheduleService.getFlightScheduleById(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getFlightSchedules(
            @RequestHeader("X-Airline-Id") Long airlineId
    ) {

        return ResponseEntity.ok(
                flightScheduleService.getFlightScheduleByAirline(airlineId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlightScheduleResponse> updateFlightSchedule(
            @PathVariable Long id,
            @RequestBody FlightScheduleRequest request
    ) throws Exception {

        return ResponseEntity.ok(
                flightScheduleService.updateFlightSchedule(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteFlightSchedule(
            @PathVariable Long id
    ) throws Exception {

        flightScheduleService.deleteFlightSchedule(id);

        ApiResponse apiResponse =
                new ApiResponse("schedule removed success");

        return ResponseEntity.ok(apiResponse);
    }
}
