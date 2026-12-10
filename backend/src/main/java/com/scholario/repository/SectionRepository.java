package com.scholario.repository;

import com.scholario.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findBySchoolIdOrderByClassRoomIdAscNameAsc(Long schoolId);
    List<Section> findByClassRoomIdOrderByNameAsc(Long classRoomId);
    List<Section> findByClassTeacherId(Long classTeacherId);
}
