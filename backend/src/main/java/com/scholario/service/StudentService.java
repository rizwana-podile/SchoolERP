package com.scholario.service;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudentService {
    PagedResponse<Student> searchStudents(Long schoolId, Long classId, Long sectionId, String q, int page, int size);
    Student getStudent(Long id);
    Student createStudent(StudentRequest req);
    Student createStudentFromEnrollment(StudentRequest req, Long academicYearId, Long admissionId, boolean createAccounts, String tempCred);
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
}
