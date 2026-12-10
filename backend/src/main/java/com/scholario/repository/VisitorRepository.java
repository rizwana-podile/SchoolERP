package com.scholario.repository;

import com.scholario.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    List<Visitor> findBySchoolIdOrderByCheckInAtDesc(Long schoolId);
}
