package com.scholario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;

@NoRepositoryBean
public interface SchoolScopedRepository<T, ID> extends JpaRepository<T, ID> {
    List<T> findBySchoolId(Long schoolId);
    long countBySchoolId(Long schoolId);
}
