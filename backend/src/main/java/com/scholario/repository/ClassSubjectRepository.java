package com.scholario.repository;

import com.scholario.entity.ClassSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassSubjectRepository extends JpaRepository<ClassSubject, Long> {
    List<ClassSubject> findBySchoolId(Long schoolId);
    List<ClassSubject> findByClassRoomId(Long classRoomId);
    boolean existsByAcademicYearIdAndClassRoomIdAndSubjectId(Long academicYearId, Long classRoomId, Long subjectId);
}
