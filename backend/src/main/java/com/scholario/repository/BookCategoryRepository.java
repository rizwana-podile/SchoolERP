package com.scholario.repository;

import com.scholario.entity.BookCategory;
import java.util.List;
import java.util.Optional;

public interface BookCategoryRepository extends SchoolScopedRepository<BookCategory, Long> {
    List<BookCategory> findBySchoolIdOrderByNameAsc(Long schoolId);
    Optional<BookCategory> findBySchoolIdAndNameIgnoreCase(Long schoolId, String name);
}
