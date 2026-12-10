package com.scholario.repository;

import com.scholario.entity.TimetablePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TimetablePeriodRepository extends JpaRepository<TimetablePeriod, Long> {
    List<TimetablePeriod> findByTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(Long timetableId);
    List<TimetablePeriod> findBySchoolIdAndTeacherIdOrderByDayOfWeekAscPeriodNumberAsc(Long schoolId, Long teacherId);
    boolean existsByTimetableIdAndDayOfWeekAndPeriodNumber(Long timetableId, String dayOfWeek, int periodNumber);
    boolean existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(Long schoolId, Long teacherId, String dayOfWeek, int periodNumber);
    boolean existsBySchoolIdAndRoomNumberAndDayOfWeekAndPeriodNumber(Long schoolId, String roomNumber, String dayOfWeek, int periodNumber);
}
