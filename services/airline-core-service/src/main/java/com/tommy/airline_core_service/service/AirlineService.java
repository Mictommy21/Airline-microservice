package com.tommy.airline_core_service.service;

import com.tommy.enums.AirlineStatus;
import com.tommy.payload.response.AirlineDropdownItem;
import com.tommy.payload.response.AirlineResponse;
import com.tommy.payload.response.request.AirlineRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AirlineService {

    AirlineResponse createAirline(AirlineRequest request, Long ownerId);

    AirlineResponse getAirlineByOwner(Long ownerId) throws Exception;

    AirlineResponse getAirlineById(Long id) throws Exception;

    Page<AirlineResponse> getAllAirlines(Pageable pageable);

    AirlineResponse updateAirline(AirlineRequest request, Long ownerId)
            throws Exception;

    void deleteAirline(Long id, Long ownerId) throws Exception;

    AirlineResponse changeStatusByAdmin(
            Long airlineId,
            AirlineStatus status
    ) throws Exception;

    List<AirlineDropdownItem> getAirlineDropdown();
}