package com.scholario.repository;

import com.scholario.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ParentRepository extends JpaRepository<Parent, Long> {
    Optional<Parent> findByUserId(Long userId);
    Optional<Parent> findBySchoolIdAndEmailIgnoreCase(Long schoolId, String email);
    List<Parent> findBySchoolIdOrderByFullNameAsc(Long schoolId);
}
