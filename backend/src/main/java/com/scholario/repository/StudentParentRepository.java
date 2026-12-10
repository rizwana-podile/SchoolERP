package com.scholario.repository;

import com.scholario.entity.StudentParent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentParentRepository extends JpaRepository<StudentParent, Long> {
    List<StudentParent> findByParentId(Long parentId);
    List<StudentParent> findByStudentId(Long studentId);
    boolean existsByStudentIdAndParentId(Long studentId, Long parentId);
}
