package com.scholario.repository;

import com.scholario.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    List<FeeStructure> findBySchoolId(Long schoolId);
    List<FeeStructure> findBySchoolIdAndClassRoomIdAndAcademicYearId(Long schoolId, Long classRoomId, Long academicYearId);
}
