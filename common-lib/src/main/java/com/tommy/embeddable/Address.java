package com.tommy.embeddable;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@Embeddable
@NoArgsConstructor@AllArgsConstructor
public class Address {
    private String street;
    private String postalCode;
}
