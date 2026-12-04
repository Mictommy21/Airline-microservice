
package com.tommy.flight_ops_service.mapper;

import com.tommy.enums.FlightStatus;
import com.tommy.flight_ops_service.model.Flight;
import com.tommy.flight_ops_service.model.FlightInstance;
import com.tommy.payload.request.FlightInstanceRequest;
import com.tommy.payload.response.AircraftResponse;
import com.tommy.payload.response.AirlineResponse;
import com.tommy.payload.response.AirportResponse;
import com.tommy.payload.response.FlightInstanceResponse;

public class FlightInstanceMapper {

    public static FlightInstance toEntity(
            FlightInstanceRequest request,
            Flight flight
    ) {

        if (request == null || flight == null) {
            return null;
        }

        return FlightInstance.builder()
                .flight(flight)
                .airlineId(flight.getAirlineId())
                .scheduleId(request.getScheduleId())
                .departureAirportId(request.getDepartureAirportId())
                .arrivalAirportId(request.getArrivalAirportId())
                .departureDateTime(request.getDepartureDateTime())
                .arrivalDateTime(request.getArrivalDateTime())
                .status(
                        request.getStatus() != null
                                ? request.getStatus()
                                : FlightStatus.SCHEDULED
                )
                .minAdvanceBookingDays(request.getMinAdvanceBookingDays())
                .maxAdvanceBookingDays(request.getMaxAdvanceBookingDays())
                .isActive(
                        request.getIsActive() != null
                                ? request.getIsActive()
                                : true
                )
                .build();
    }

    public static FlightInstanceResponse toResponse(
            FlightInstance fi,
            AircraftResponse aircraftResponse,
            AirlineResponse airline,
            AirportResponse departureAirport,
            AirportResponse arrivalAirport
    ) {

        if (fi == null) {
            return null;
        }

        return FlightInstanceResponse.builder()
                .id(fi.getId())
                .flightId(
                        fi.getFlight() != null
                                ? fi.getFlight().getId()
                                : null
                )
                .flightNumber(
                        fi.getFlight() != null
                                ? fi.getFlight().getFlightNumber()
                                : null
                )
                .aircraftId(
                        fi.getFlight() != null
                                ? fi.getFlight().getAircraftId()
                                : null
                )
                .aircraftModal(
                        aircraftResponse != null
                                ? aircraftResponse.getModel()
                                : null
                )
                .aircraftCode(
                        aircraftResponse != null
                                ? aircraftResponse.getCode()
                                : null
                )
                .airlineId(fi.getAirlineId())
                .airlineName(
                        airline != null ? airline.getName() : null
                )
                .airlineLogo(
                        airline != null ? airline.getLogoUrl() : null
                )
                .departureAirport(departureAirport)
                .arrivalAirport(arrivalAirport)
                .departureDateTime(fi.getDepartureDateTime())
                .arrivalDateTime(fi.getArrivalDateTime())
                .formattedDuration(fi.getFormatedDuration())
                .totalSeats(fi.getTotalSeats())
                .availableSeats(fi.getAvailableSeats())
                .status(fi.getStatus())
                .minAdvanceBookingDays(fi.getMinAdvanceBookingDays())
                .maxAdvanceBookingDays(fi.getMaxAdvanceBookingDays())
                .isActive(fi.getIsActive())
                .build();
    }

    public static void updateEntity(
            FlightInstanceRequest request,
            FlightInstance existing
    ) {

        if (request == null || existing == null) {
            return;
        }

        if (request.getDepartureAirportId() != null) {
            existing.setDepartureAirportId(request.getDepartureAirportId());
        }

        if (request.getArrivalAirportId() != null) {
            existing.setArrivalAirportId(request.getArrivalAirportId());
        }

        if (request.getDepartureDateTime() != null) {
            existing.setDepartureDateTime(request.getDepartureDateTime());
        }

        if (request.getArrivalDateTime() != null) {
            existing.setArrivalDateTime(request.getArrivalDateTime());
        }

        if (request.getAvailableSeats() != null) {
            existing.setAvailableSeats(request.getAvailableSeats());
        }

        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }

        if (request.getMinAdvanceBookingDays() != null) {
            existing.setMinAdvanceBookingDays(
                    request.getMinAdvanceBookingDays()
            );
        }

        if (request.getMaxAdvanceBookingDays() != null) {
            existing.setMaxAdvanceBookingDays(
                    request.getMaxAdvanceBookingDays()
            );
        }

        if (request.getIsActive() != null) {
            existing.setIsActive(request.getIsActive());
        }
    }
}
