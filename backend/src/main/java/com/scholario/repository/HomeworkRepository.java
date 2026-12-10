package com.scholario.repository;

import com.scholario.entity.Homework;
import java.time.LocalDate;
import java.util.List;

public interface HomeworkRepository extends SchoolScopedRepository<Homework, Long> {
    List<Homework> findBySchoolIdOrderByDueDateDesc(Long schoolId);
    List<Homework> findBySectionIdOrderByDueDateDesc(Long sectionId);
    List<Homework> findByTeacherIdOrderByDueDateDesc(Long teacherId);
    List<Homework> findBySectionIdAndDueDateGreaterThanEqualOrderByDueDateAsc(Long sectionId, LocalDate from);
}
