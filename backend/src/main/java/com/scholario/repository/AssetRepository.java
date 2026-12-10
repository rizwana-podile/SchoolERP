package com.scholario.repository;

import com.scholario.entity.Asset;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends SchoolScopedRepository<Asset, Long> {
    List<Asset> findBySchoolIdOrderByNameAsc(Long schoolId);
    List<Asset> findBySchoolIdAndConditionStatus(Long schoolId, String conditionStatus);
    Optional<Asset> findByAssetTag(String assetTag);
}
