package com.scholario.repository;

import com.scholario.entity.TransportVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransportVehicleRepository extends JpaRepository<TransportVehicle, Long> {
    List<TransportVehicle> findBySchoolIdOrderByVehicleNumberAsc(Long schoolId);
}
