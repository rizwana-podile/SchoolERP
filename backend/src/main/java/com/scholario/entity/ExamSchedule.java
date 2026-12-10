package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "exam_schedules")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ExamSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "examination_id", nullable = false)
    private Long examinationId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    @Column(name = "start_time", nullable = false, length = 20)
    private String startTime;

    @Column(name = "end_time", nullable = false, length = 20)
    private String endTime;

    @Column(name = "room_number", length = 30)
    private String roomNumber;
}
