package com.tommy.airline_core_service.service.impl;

import com.tommy.airline_core_service.mapper.AircraftMapper;
import com.tommy.airline_core_service.model.Aircraft;
import com.tommy.airline_core_service.model.Airline;
import com.tommy.airline_core_service.repository.AircraftRepository;
import com.tommy.airline_core_service.repository.AirlineRepository;
import com.tommy.airline_core_service.service.AircraftService;
import com.tommy.payload.response.AircraftResponse;
import com.tommy.payload.response.request.AircraftRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AircraftServiceImpl implements AircraftService {

    private final AircraftRepository aircraftRepository;

    private final AirlineRepository airlineRepository;

    @Override
    public AircraftResponse createAircraft(
            AircraftRequest request,
            Long ownerId
    ) throws Exception {

        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("Airline not exist for this owner ID")
                );

        Aircraft aircraft = AircraftMapper.toEntity(request, airline);

        if (aircraftRepository.existsByCode(aircraft.getCode())) {
            throw new Exception("Code already exists with another aircraft");
        }

        if (aircraft.getSeatingCapacity() < aircraft.getTotalSeats()) {
            throw new Exception("Seating capacity cannot be less than total seats");
        }

        return AircraftMapper.toResponse(
                aircraftRepository.save(aircraft)
        );
    }

    @Override
    public AircraftResponse getAircraftById(Long id) throws Exception {

        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(
                        () -> new Exception("Aircraft does not exist with ID: " + id)
                );

        return AircraftMapper.toResponse(aircraft);
    }

    @Override
    public List<AircraftResponse> listAllAircraftByOwner(Long ownerId)
            throws Exception {

        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("This owner does not have an airline")
                );

        return aircraftRepository.findByAirlineId(airline.getId())
                .stream()
                .map(AircraftMapper::toResponse)
                .toList();
    }

    @Override
    public AircraftResponse updateAircraft(
            Long id,
            AircraftRequest request,
            Long ownerId
    ) throws Exception {

        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("This owner does not have an airline")
                );

        Aircraft aircraft = aircraftRepository.findByIdAndAirlineId(
                id,
                airline.getId()
        );

        if (aircraft == null) {
            throw new Exception("Aircraft does not exist with ID: " + id);
        }

        if (request.getCode() != null
                && !aircraft.getCode().equals(request.getCode())
                && aircraftRepository.existsByCode(request.getCode())) {

            throw new Exception("Code already exists with another aircraft");
        }

        AircraftMapper.updateEntity(aircraft, request);

        return AircraftMapper.toResponse(
                aircraftRepository.save(aircraft)
        );
    }

    @Override
    public void deleteAircraft(Long id, Long ownerId) throws Exception {

        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("This owner does not have an airline")
                );

        Aircraft aircraft = aircraftRepository.findByIdAndAirlineId(
                id,
                airline.getId()
        );

        if (aircraft == null) {
            throw new Exception("Aircraft does not exist with ID: " + id);
        }

        aircraftRepository.delete(aircraft);
    }
}