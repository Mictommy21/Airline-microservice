package com.tommy.payload.response.request;

import com.tommy.enums.AirlineStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AirlineRequest {
    @NotBlank(message = "iata code is mandatory")
    @Size(min = 2, message = "IATA code must be exactly 2 characters")
    private String iataCode;

    @NotBlank
    @Size(min=3,max = 3, message = "ICAO code must be exactly 3 characters")
    private String icaoCode;

    @NotBlank(message = "airline name is mandatory")
    private String name;

    private String alias;

    private String logoUrl;

    private String website;

    private AirlineStatus status;

    private String alliance;

    private Long HeadquartersCityId;

    private String supportEmail;

    private String supportPhone;

    private String supportHours;

}
