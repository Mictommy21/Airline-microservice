
package com.tommy.flight_ops_service.controller;

import com.tommy.enums.FlightStatus;
import com.tommy.flight_ops_service.service.FlightService;
import com.tommy.payload.response.FlightResponse;
import com.tommy.payload.response.request.FlightRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    public ResponseEntity<FlightResponse> createFlight(
            @Valid @RequestBody FlightRequest flightRequest,
            @RequestHeader("Airline-id") Long airlineId
    ) throws Exception {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flightService.createFlight(airlineId, flightRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightResponse> getFlightById(
            @PathVariable Long id
    ) throws Exception {

        return ResponseEntity.ok(flightService.getFlightById(id));
    }

    @GetMapping("/airline")
    public ResponseEntity<Page<FlightResponse>> getFlightByAirline(
            @RequestHeader("Airline-id") Long airlineId,
            @RequestParam(required = false) Long departureAirportId,
            @RequestParam(required = false) Long arrivalAirportId,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                flightService.getFlightByAirline(
                        airlineId,
                        departureAirportId,
                        arrivalAirportId,
                        pageable
                )
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<FlightResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam FlightStatus status
    ) throws Exception {

        return ResponseEntity.ok(flightService.changeStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(
            @PathVariable Long id,
            @RequestHeader("Airline-id") Long airlineId
    ) throws Exception {

        flightService.deleteFlight(airlineId, id);

        return ResponseEntity.noContent().build();
    }
}
