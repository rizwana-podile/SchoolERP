package com.scholario.service;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AcademicAdmissionService {
    // Admissions & Visitors
    List<Admission> listAdmissions(Long schoolId);
    Admission createAdmission(AdmissionRequest req, boolean publicSubmit);
    AdmissionDocument uploadAdmissionDocument(Long admissionId, String docType, MultipartFile file);
    List<AdmissionDocument> listAdmissionDocuments(Long admissionId);
    Admission verifyOrScheduleInterview(Long admissionId, String status, String interviewDate, String interviewNotes, Boolean feePaid);
    Map<String, Object> approveAndEnroll(Long admissionId, AdmissionApproveRequest req);
    Admission rejectAdmission(Long admissionId, String remarks);

    List<Visitor> listVisitors();
    Visitor checkInVisitor(Visitor v);
    Visitor checkOutVisitor(Long id);

    // Students & Parents
    PagedResponse<Student> searchStudents(Long schoolId, Long classId, Long sectionId, String q, int page, int size);
    Student getStudent(Long id);
    Student createStudent(StudentRequest req);
    Student updateStudent(Long id, StudentRequest req);
    void withdrawStudent(Long id, String status);
    List<StudentEnrollment> listEnrollments(Long studentId);
    List<StudentEnrollment> promoteStudents(PromoteStudentsRequest req);
    byte[] studentIdCardPdf(Long studentId);
    StudentDocument uploadStudentDocument(Long studentId, String docType, MultipartFile file);
    List<StudentDocument> listStudentDocuments(Long studentId);

    List<Parent> listParents();
    List<Student> myChildren();
    StudentParent linkParent(Long studentId, Long parentId, String relationship);

    // Academics & Timetable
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
