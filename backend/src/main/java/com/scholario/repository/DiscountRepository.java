package com.scholario.repository;

import com.scholario.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiscountRepository extends JpaRepository<Discount, Long> {
    List<Discount> findBySchoolId(Long schoolId);
}
