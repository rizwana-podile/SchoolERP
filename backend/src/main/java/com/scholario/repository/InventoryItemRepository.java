package com.scholario.repository;

import com.scholario.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findBySchoolIdOrderByNameAsc(Long schoolId);
}
