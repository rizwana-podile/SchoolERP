package com.scholario.repository;

import com.scholario.entity.InventoryItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends SchoolScopedRepository<InventoryItem, Long> {
    List<InventoryItem> findBySchoolIdOrderByNameAsc(Long schoolId);
    Optional<InventoryItem> findBySchoolIdAndItemCode(Long schoolId, String itemCode);

    @Query("SELECT i FROM InventoryItem i WHERE i.schoolId = :schoolId AND i.quantity <= i.minThreshold ORDER BY i.quantity ASC")
    List<InventoryItem> findLowStockItems(@Param("schoolId") Long schoolId);
}
