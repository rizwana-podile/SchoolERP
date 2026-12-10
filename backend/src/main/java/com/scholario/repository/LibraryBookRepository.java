package com.scholario.repository;

import com.scholario.entity.LibraryBook;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LibraryBookRepository extends JpaRepository<LibraryBook, Long> {
    List<LibraryBook> findBySchoolIdOrderByTitleAsc(Long schoolId);
    boolean existsBySchoolIdAndIsbn(Long schoolId, String isbn);
}
