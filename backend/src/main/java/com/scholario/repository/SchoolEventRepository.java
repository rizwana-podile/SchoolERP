package com.scholario.repository;

import com.scholario.entity.SchoolEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SchoolEventRepository extends JpaRepository<SchoolEvent, Long> {
    List<SchoolEvent> findBySchoolIdOrderByEventDateAsc(Long schoolId);
}
