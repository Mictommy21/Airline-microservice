package com.tommy.user_service.controller;

import com.tommy.payload.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping
    public ApiResponse HomeController(){
        ApiResponse apiResponse = new ApiResponse("Hi everyone im user service of airline system");
        return apiResponse;
    }
}
