package com.scholario.repository;

import com.scholario.entity.Hostel;
import java.util.List;

public interface HostelRepository extends SchoolScopedRepository<Hostel, Long> {
    List<Hostel> findBySchoolIdOrderByNameAsc(Long schoolId);
    List<Hostel> findBySchoolIdAndHostelType(Long schoolId, String hostelType);
}
