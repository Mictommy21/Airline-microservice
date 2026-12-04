
package com.tommy.airline_core_service.service.impl;

import com.tommy.airline_core_service.mapper.AirlineMapper;
import com.tommy.airline_core_service.model.Airline;
import com.tommy.airline_core_service.repository.AirlineRepository;
import com.tommy.airline_core_service.service.AirlineService;
import com.tommy.enums.AirlineStatus;
import com.tommy.payload.response.AirlineDropdownItem;
import com.tommy.payload.response.AirlineResponse;
import com.tommy.payload.response.request.AirlineRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class AirlineServiceImpl implements AirlineService {

    private final AirlineRepository airlineRepository;

    @Override
    public AirlineResponse createAirline(AirlineRequest request, Long ownerId) {
        Airline airline = AirlineMapper.toEntity(request, ownerId);
        Airline savedAirline = airlineRepository.save(airline);
        return AirlineMapper.toResponse(savedAirline);
    }

    @Override
    public AirlineResponse getAirlineByOwner(Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("Airline not found with owner ID: " + ownerId)
                );

        return AirlineMapper.toResponse(airline);
    }

    @Override
    public AirlineResponse getAirlineById(Long id) throws Exception {
        Airline airline = airlineRepository.findById(id)
                .orElseThrow(
                        () -> new Exception("Airline not found with ID: " + id)
                );

        return AirlineMapper.toResponse(airline);
    }

    @Override
    public Page<AirlineResponse> getAllAirlines(Pageable pageable) {
        return airlineRepository.findAll(pageable)
                .map(AirlineMapper::toResponse);
    }

    @Override
    public AirlineResponse updateAirline(AirlineRequest request, Long ownerId)
            throws Exception {

        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(
                        () -> new Exception("Airline not found with owner ID: " + ownerId)
                );

        AirlineMapper.updateEntity(airline, request);

        Airline savedAirline = airlineRepository.save(airline);

        return AirlineMapper.toResponse(savedAirline);
    }

    @Override
    public void deleteAirline(Long id, Long ownerId) throws Exception {
        Airline airline = airlineRepository.findById(id)
                .orElseThrow(
                        () -> new Exception("Airline not found with ID: " + id)
                );

        if (!ownerId.equals(airline.getOwnerId())) {
            throw new Exception("You are not authorized to delete this airline");
        }

        airlineRepository.delete(airline);
    }

    @Override
    public AirlineResponse changeStatusByAdmin(
            Long airlineId,
            AirlineStatus status
    ) throws Exception {

        Airline airline = airlineRepository.findById(airlineId)
                .orElseThrow(
                        () -> new Exception("Airline not found with ID: " + airlineId)
                );

        airline.setStatus(status);

        Airline updatedAirline = airlineRepository.save(airline);

        return AirlineMapper.toResponse(updatedAirline);
    }

    @Override
    public List<AirlineDropdownItem> getAirlineDropdown() {
        return airlineRepository.findByStatus(AirlineStatus.ACTIVE)
                .stream()
                .map(a -> AirlineDropdownItem.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .iataCode(a.getIataCode())
                        .icaoCode(a.getIcaoCode())
                        .logoUrl(a.getLogoUrl())
                        .build())
                .toList();
    }
}
