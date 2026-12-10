package com.scholario.repository;

import com.scholario.entity.Scholarship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {
    List<Scholarship> findBySchoolId(Long schoolId);
}
