package com.scholario.repository;

import com.scholario.entity.TeacherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment, Long> {
    List<TeacherAssignment> findBySchoolId(Long schoolId);
    List<TeacherAssignment> findByTeacherId(Long teacherId);
    boolean existsByAcademicYearIdAndSectionIdAndSubjectId(Long academicYearId, Long sectionId, Long subjectId);
    boolean existsByTeacherIdAndSectionId(Long teacherId, Long sectionId);
    boolean existsByTeacherIdAndSectionIdAndSubjectId(Long teacherId, Long sectionId, Long subjectId);
}
