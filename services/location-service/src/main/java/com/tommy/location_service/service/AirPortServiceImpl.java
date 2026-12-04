package com.tommy.location_service.service;

import com.tommy.location_service.mapper.AirportMapper;
import com.tommy.location_service.model.Airport;
import com.tommy.location_service.model.City;
import com.tommy.location_service.repository.AirportRepository;
import com.tommy.location_service.repository.CityRepository;
import com.tommy.payload.response.AirportResponse;
import com.tommy.payload.response.request.AirportRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AirPortServiceImpl implements AirportService {

    private final AirportRepository airportRepository;
    private final CityRepository cityRepository;

    @Override
    public AirportResponse createAirport(AirportRequest request)
            throws Exception {

        if (airportRepository.findByIataCode(request.getIataCode()).isPresent()) {
            throw new Exception("Airport with IATA code already exists");
        }

        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new Exception("City not found"));

        Airport airport = AirportMapper.toEntity(request);
        airport.setCity(city);

        Airport savedAirport = airportRepository.save(airport);

        return AirportMapper.toResponse(savedAirport);
    }

    @Override
    public AirportResponse getAirportById(Long id) throws Exception {

        Airport airport = airportRepository.findById(id)
                .orElseThrow(
                        () -> new Exception(
                                "Airport does not exist with ID: " + id
                        )
                );

        return AirportMapper.toResponse(airport);
    }

    @Override
    public List<AirportResponse> getAllAirports() {

        return airportRepository.findAll()
                .stream()
                .map(AirportMapper::toResponse)
                .toList();
    }

    @Override
    public AirportResponse updateAirport(Long id, AirportRequest request)
            throws Exception {

        Airport existingAirport = airportRepository.findById(id)
                .orElseThrow(
                        () -> new Exception(
                                "Airport does not exist with ID: " + id
                        )
                );

        if (request.getIataCode() != null
                && !request.getIataCode().equals(existingAirport.getIataCode())
                && airportRepository.findByIataCode(request.getIataCode())
                .isPresent()) {

            throw new Exception("Airport with IATA code already exists");
        }

        if (request.getCityId() != null) {
            City city = cityRepository.findById(request.getCityId())
                    .orElseThrow(
                            () -> new Exception("City not found")
                    );

            existingAirport.setCity(city);
        }

        AirportMapper.updateEntity(request, existingAirport);

        Airport updatedAirport = airportRepository.save(existingAirport);

        return AirportMapper.toResponse(updatedAirport);
    }

    @Override
    public void deleteAirport(Long id) throws Exception {

        Airport airport = airportRepository.findById(id)
                .orElseThrow(
                        () -> new Exception(
                                "Airport does not exist with ID: " + id
                        )
                );

        airportRepository.delete(airport);
    }

    @Override
    public List<AirportResponse> getAirportByCityId(Long cityId) {

        return airportRepository.findByCity_Id(cityId)
                .stream()
                .map(AirportMapper::toResponse)
                .toList();
    }
}