package com.scholario.repository;

import com.scholario.entity.Assignment;
import java.time.Instant;
import java.util.List;

public interface AssignmentRepository extends SchoolScopedRepository<Assignment, Long> {
    List<Assignment> findBySchoolIdOrderByDueDateDesc(Long schoolId);
    List<Assignment> findBySectionIdOrderByDueDateDesc(Long sectionId);
    List<Assignment> findByTeacherIdOrderByDueDateDesc(Long teacherId);
    List<Assignment> findBySectionIdAndDueDateAfterOrderByDueDateAsc(Long sectionId, Instant after);
}
