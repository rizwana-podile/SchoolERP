package com.scholario.repository;

import com.scholario.entity.Hostel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HostelRepository extends JpaRepository<Hostel, Long> {
    List<Hostel> findBySchoolIdOrderByNameAsc(Long schoolId);
}
