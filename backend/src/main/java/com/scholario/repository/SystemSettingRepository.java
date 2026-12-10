package com.scholario.repository;

import com.scholario.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {
    List<SystemSetting> findBySchoolId(Long schoolId);
    List<SystemSetting> findBySchoolIdIsNull();
    Optional<SystemSetting> findBySchoolIdAndSettingKey(Long schoolId, String settingKey);
    Optional<SystemSetting> findBySchoolIdIsNullAndSettingKey(String settingKey);
}
