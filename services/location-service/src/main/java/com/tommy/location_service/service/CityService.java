package com.tommy.location_service.service;

import com.tommy.payload.response.CityResponse;
import com.tommy.payload.response.request.CityRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CityService {

    CityResponse createCity(CityRequest request) throws Exception;

    CityResponse getCityById(Long id) throws Exception;

    CityResponse updateCity(Long id, CityRequest request) throws Exception;

    void deleteCity(Long id) throws Exception;

    Page<CityResponse> getAllCities(Pageable pageable);

    Page<CityResponse> searchCities(String keyword, Pageable pageable);

    Page<CityResponse> getCitiesByCountryCode(
            String countryCode,
            Pageable pageable
    );

    boolean cityExisting(String cityCode);

    Boolean cityExists(String upperCase);
}
