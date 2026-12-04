package com.tommy.airline_core_service.service;

import com.tommy.payload.response.AircraftResponse;
import com.tommy.payload.response.request.AircraftRequest;

import java.util.List;

public interface AircraftService {

    AircraftResponse createAircraft(
            AircraftRequest request,
            Long ownerId
    ) throws Exception;

    AircraftResponse getAircraftById(Long id) throws Exception;

    List<AircraftResponse> listAllAircraftByOwner(Long ownerId)
            throws Exception;

    AircraftResponse updateAircraft(
            Long id,
            AircraftRequest request,
            Long ownerId
    ) throws Exception;

    void deleteAircraft(Long id, Long ownerId) throws Exception;
}