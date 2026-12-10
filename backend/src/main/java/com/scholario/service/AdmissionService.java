package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.Admission;
import com.scholario.entity.AdmissionDocument;
import com.scholario.entity.Visitor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AdmissionService {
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
}
