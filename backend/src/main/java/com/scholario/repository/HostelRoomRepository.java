package com.scholario.repository;

import com.scholario.entity.HostelRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HostelRoomRepository extends JpaRepository<HostelRoom, Long> {
    List<HostelRoom> findBySchoolIdOrderByRoomNumberAsc(Long schoolId);
    List<HostelRoom> findByHostelIdOrderByRoomNumberAsc(Long hostelId);
}
