package com.scholario.repository;

import com.scholario.entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassRoomRepository extends JpaRepository<ClassRoom, Long> {
    List<ClassRoom> findBySchoolIdOrderByNumericLevelAsc(Long schoolId);
    List<ClassRoom> findBySchoolIdAndAcademicYearIdOrderByNumericLevelAsc(Long schoolId, Long academicYearId);
    long countBySchoolId(Long schoolId);
}
