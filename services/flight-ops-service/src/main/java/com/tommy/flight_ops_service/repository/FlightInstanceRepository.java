
package com.tommy.flight_ops_service.repository;

import com.tommy.flight_ops_service.model.FlightInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FlightInstanceRepository
        extends JpaRepository<FlightInstance, Long>,
        JpaSpecificationExecutor<FlightInstance> {

}
