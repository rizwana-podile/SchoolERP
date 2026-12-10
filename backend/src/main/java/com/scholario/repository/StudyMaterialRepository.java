package com.scholario.repository;

import com.scholario.entity.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {
    List<StudyMaterial> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    List<StudyMaterial> findByClassRoomIdOrderByCreatedAtDesc(Long classRoomId);
}
