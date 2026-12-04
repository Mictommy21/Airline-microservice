package com.tommy.airline_core_service.controller;

import com.tommy.payload.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping
    public ApiResponse homeController(){
        ApiResponse apiResponse = new ApiResponse(
                "hey everyone, im airline core service amd i will manage airlines"
        );
        return apiResponse;
    }

}
