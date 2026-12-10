package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "timetable_periods")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TimetablePeriod {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "timetable_id", nullable = false)
    private Long timetableId;

    @Column(name = "day_of_week", nullable = false, length = 15)
    private String dayOfWeek;

    @Column(name = "period_number", nullable = false)
    private int periodNumber;

    @Column(name = "start_time", nullable = false, length = 15)
    private String startTime;

    @Column(name = "end_time", nullable = false, length = 15)
    private String endTime;

    @Column(name = "subject_id")
    private Long subjectId;

    @Column(name = "teacher_id")
    private Long teacherId;

    @Column(name = "substitute_teacher_id")
    private Long substituteTeacherId;

    @Column(name = "room_number", length = 30)
    private String roomNumber;

    @Builder.Default @Column(name = "is_break", nullable = false)
    private boolean breakPeriod = false;
}
