package com.scholario.repository;

import com.scholario.entity.BookReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookReservationRepository extends JpaRepository<BookReservation, Long> {
    List<BookReservation> findBySchoolIdOrderByReservedAtDesc(Long schoolId);
    List<BookReservation> findByUserIdOrderByReservedAtDesc(Long userId);
}
