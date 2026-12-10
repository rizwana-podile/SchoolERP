package com.scholario.repository;

import com.scholario.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    List<Notification> findByUserIdOrTargetRoleOrderByCreatedAtDesc(Long userId, String targetRole);
}
