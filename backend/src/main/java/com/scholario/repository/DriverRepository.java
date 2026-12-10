package com.scholario.repository;

import com.scholario.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    List<Driver> findBySchoolIdOrderByFullNameAsc(Long schoolId);
}
