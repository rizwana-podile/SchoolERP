package com.scholario.repository;

import com.scholario.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findBySchoolIdOrderByNameAsc(Long schoolId);
}
