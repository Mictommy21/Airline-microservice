
package com.tommy.flight_ops_service.service.impl;

import com.tommy.enums.FlightStatus;
import com.tommy.flight_ops_service.mapper.FlightScheduleMapper;
import com.tommy.flight_ops_service.model.Flight;
import com.tommy.flight_ops_service.model.FlightSchedule;
import com.tommy.flight_ops_service.repository.FlightRepository;
import com.tommy.flight_ops_service.repository.FlightScheduleRepository;
import com.tommy.flight_ops_service.service.FlightInstanceService;
import com.tommy.flight_ops_service.service.FlightScheduleService;
import com.tommy.payload.request.FlightInstanceRequest;
import com.tommy.payload.request.FlightScheduleRequest;
import com.tommy.payload.response.AirportResponse;
import com.tommy.payload.response.FlightScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightScheduleServiceImpl implements FlightScheduleService {

    private final FlightRepository flightRepository;
    private final FlightScheduleRepository flightScheduleRepository;
    private final FlightInstanceService flightInstanceService;

    @Override
    public FlightScheduleResponse createFlightSchedule(
            Long airlineId,
            FlightScheduleRequest request
    ) throws Exception {

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() ->
                        new Exception("Flight not found with given id")
                );

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new Exception("End date is before start date");
        }

        FlightSchedule flightSchedule =
                FlightScheduleMapper.toEntity(request, flight);

        FlightSchedule savedSchedule =
                flightScheduleRepository.save(flightSchedule);

        List<DayOfWeek> operatingDays =
                savedSchedule.getOperatingDays();

        LocalDate startDate = savedSchedule.getStartDate();
        LocalDate endDate = savedSchedule.getEndDate();

        FlightInstanceRequest flightInstanceRequest =
                FlightInstanceRequest.builder()
                        .scheduleId(savedSchedule.getId())
                        .flightId(flight.getId())
                        .arrivalAirportId(flight.getArrivalAirportId())
                        .departureAirportId(flight.getDepartureAirportId())
                        .status(FlightStatus.SCHEDULED)
                        .build();

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            if (operatingDays != null &&
                    operatingDays.contains(date.getDayOfWeek())) {

                flightInstanceRequest.setDepartureDateTime(
                        LocalDateTime.of(
                                date,
                                savedSchedule.getDepartureTime()
                        )
                );

                LocalDate arrivalDate = date;

                if (savedSchedule.getArrivalTime()
                        .isBefore(savedSchedule.getDepartureTime())) {
                    arrivalDate = date.plusDays(1);
                }

                flightInstanceRequest.setArrivalDateTime(
                        LocalDateTime.of(
                                arrivalDate,
                                savedSchedule.getArrivalTime()
                        )
                );

                flightInstanceService.createFlightInstance(
                        airlineId,
                        flightInstanceRequest
                );
            }
        }

        return convertToFlightScheduleResponse(savedSchedule);
    }

    @Override
    public FlightScheduleResponse getFlightScheduleById(
            Long id
    ) throws Exception {

        FlightSchedule flightSchedule =
                flightScheduleRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception(
                                        "Flight schedule not found with id " + id
                                )
                        );

        return convertToFlightScheduleResponse(flightSchedule);
    }

    @Override
    public List<FlightScheduleResponse> getFlightScheduleByAirline(
            Long airlineId
    ) {

        List<FlightSchedule> schedules =
                flightScheduleRepository.findByFlightAirlineId(airlineId);

        return schedules.stream()
                .map(this::convertToFlightScheduleResponse)
                .toList();
    }

    @Override
    public FlightScheduleResponse updateFlightSchedule(
            Long id,
            FlightScheduleRequest request
    ) throws Exception {

        FlightSchedule flightSchedule =
                flightScheduleRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception(
                                        "Flight schedule not found with id " + id
                                )
                        );

        FlightScheduleMapper.updateEntity(request, flightSchedule);

        FlightSchedule updatedSchedule =
                flightScheduleRepository.save(flightSchedule);

        return convertToFlightScheduleResponse(updatedSchedule);
    }

    @Override
    public void deleteFlightSchedule(Long id) throws Exception {

        FlightSchedule flightSchedule =
                flightScheduleRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception(
                                        "Flight schedule not found with id " + id
                                )
                        );

        flightScheduleRepository.delete(flightSchedule);
    }

    private FlightScheduleResponse convertToFlightScheduleResponse(
            FlightSchedule flightSchedule
    ) {

        AirportResponse departureAirport =
                AirportResponse.builder()
                        .id(flightSchedule.getDepartureAirportId())
                        .build();

        AirportResponse arrivalAirport =
                AirportResponse.builder()
                        .id(flightSchedule.getArrivalAirportId())
                        .build();

        return FlightScheduleMapper.toResponse(
                flightSchedule,
                arrivalAirport,
                departureAirport
        );
    }
}
