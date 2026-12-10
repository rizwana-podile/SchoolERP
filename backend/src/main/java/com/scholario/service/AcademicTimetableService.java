package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;

import java.util.List;

public interface AcademicTimetableService {
    List<AcademicYear> listAcademicYears(Long schoolId);
    AcademicYear createAcademicYear(AcademicYear ay);
    AcademicYear activateAcademicYear(Long id);

    List<Department> listDepartments();
    Department createDepartment(Department d);

    List<ClassRoom> listClasses(Long schoolId);
    ClassRoom createClass(ClassRoom c);

    List<Section> listSections(Long classRoomId);
    Section createSection(Section s);

    List<Subject> listSubjects();
    Subject createSubject(Subject s);

    List<ClassSubject> listClassSubjects(Long classRoomId);
    ClassSubject assignSubjectToClass(ClassSubject cs);

    List<Teacher> listTeachers();
    Teacher createTeacher(Teacher t);

    List<TeacherAssignment> listTeacherAssignments();
    TeacherAssignment assignTeacher(TeacherAssignment ta);

    List<TimetablePeriod> listTimetablePeriods(Long classRoomId, Long sectionId, Long teacherId);
    TimetablePeriod addTimetablePeriod(TimetablePeriodRequest req);
    void deleteTimetablePeriod(Long id);
    byte[] timetablePdf(Long classRoomId, Long sectionId);
}
