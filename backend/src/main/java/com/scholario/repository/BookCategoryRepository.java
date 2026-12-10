package com.scholario.repository;

import com.scholario.entity.BookCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookCategoryRepository extends JpaRepository<BookCategory, Long> {
    List<BookCategory> findBySchoolIdOrderByNameAsc(Long schoolId);
}
