package com.scholario.repository;

import com.scholario.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {
    List<Homework> findBySchoolIdOrderByDueDateDesc(Long schoolId);
    List<Homework> findBySectionIdOrderByDueDateDesc(Long sectionId);
    List<Homework> findByTeacherIdOrderByDueDateDesc(Long teacherId);
}
