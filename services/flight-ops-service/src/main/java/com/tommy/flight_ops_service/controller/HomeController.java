
package com.tommy.flight_ops_service.controller;

import com.tommy.payload.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public ApiResponse home() {
        return new ApiResponse(
                "Flight Operations Service manages Flights, " +
                        "Flight Schedules, and Flight Instances. " +
                        "It represents the core operational flight lifecycle."
        );
    }
}
