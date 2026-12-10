package com.scholario.repository;

import com.scholario.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySchoolIdOrderByDueDateDesc(Long schoolId);
    List<Assignment> findBySectionIdOrderByDueDateDesc(Long sectionId);
    List<Assignment> findByTeacherIdOrderByDueDateDesc(Long teacherId);
}
