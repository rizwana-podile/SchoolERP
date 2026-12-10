package com.scholario.repository;

import com.scholario.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySchoolId(Long schoolId);
    Optional<Timetable> findByAcademicYearIdAndSectionId(Long academicYearId, Long sectionId);
}
