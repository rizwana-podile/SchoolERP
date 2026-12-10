package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.LmsService;
import com.scholario.validation.FileUploadValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LmsServiceImpl implements LmsService {

    private final HomeworkRepository hwRepo;
    private final AssignmentRepository assignRepo;
    private final AssignmentSubmissionRepository subRepo;
    private final StudyMaterialRepository smRepo;
    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;
    private final NotificationRepository notifRepo;
    private final FileUploadValidator fileValidator;
    private final TenantAccessHelper tenant;

    @Override
    public List<Homework> listHomework(Long sectionId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return hwRepo.findBySectionIdOrderByDueDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentSectionId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            return tenant.getLinkedChildIds(p.getId()).stream()
                    .map(id -> studentRepo.findById(id).orElse(null)).filter(Objects::nonNull)
                    .flatMap(s -> hwRepo.findBySectionIdOrderByDueDateDesc(s.getCurrentSectionId()).stream()).toList();
        }
        return sectionId != null ? hwRepo.findBySectionIdOrderByDueDateDesc(sectionId)
                : hwRepo.findBySchoolIdOrderByDueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Homework createHomework(Homework hw) {
        UserPrincipal p = tenant.current();
        hw.setSchoolId(p.getSchoolId());
        if (hw.getTeacherId() == null) {
            hw.setTeacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L));
        }
        Homework saved = hwRepo.save(hw);
        notifRepo.save(Notification.builder().schoolId(p.getSchoolId()).targetRole("STUDENT")
                .title("New Homework: " + saved.getTitle())
                .message("Due on " + saved.getDueDate() + ": " + saved.getInstructions())
                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
        return saved;
    }

    @Override
    public List<Assignment> listAssignments(Long sectionId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return assignRepo.findBySectionIdOrderByDueDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentSectionId());
        }
        return sectionId != null ? assignRepo.findBySectionIdOrderByDueDateDesc(sectionId)
                : assignRepo.findBySchoolIdOrderByDueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Assignment createAssignment(Assignment a) {
        UserPrincipal p = tenant.current();
        a.setSchoolId(p.getSchoolId());
        if (a.getTeacherId() == null) a.setTeacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L));
        return assignRepo.save(a);
    }

    @Override
    public List<AssignmentSubmission> listSubmissions(Long assignmentId) {
        UserPrincipal p = tenant.current();
        Assignment a = assignRepo.findById(assignmentId).orElseThrow(() -> AppException.notFound("Assignment not found"));
        tenant.assertSchoolMatch(a.getSchoolId());
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return subRepo.findByAssignmentIdAndStudentId(assignmentId, own.getId()).map(List::of).orElse(List.of());
        }
        return subRepo.findByAssignmentId(assignmentId);
    }

    @Override
    @Transactional
    public AssignmentSubmission submitAssignment(Long assignmentId, String submissionText, MultipartFile file) {
        UserPrincipal p = tenant.current();
        Assignment a = assignRepo.findById(assignmentId).orElseThrow(() -> AppException.notFound("Assignment not found"));
        tenant.assertSchoolMatch(a.getSchoolId());
        Student stu = tenant.getOwnStudentOrThrow(p.getId());
        String path = (file != null && !file.isEmpty()) ? fileValidator.storeValidatedFile(file, "submissions/" + assignmentId) : null;
        AssignmentSubmission sub = subRepo.findByAssignmentIdAndStudentId(assignmentId, stu.getId())
                .orElseGet(() -> AssignmentSubmission.builder().assignmentId(assignmentId).studentId(stu.getId()).build());
        sub.setSubmissionText(submissionText);
        if (path != null) {
            sub.setFileName(file.getOriginalFilename());
            sub.setFilePath(path);
        }
        sub.setLateSubmission(Instant.now().isAfter(a.getDueDate()));
        sub.setStatus(sub.isLateSubmission() ? "LATE_SUBMITTED" : "SUBMITTED");
        sub.setSubmittedAt(Instant.now());
        return subRepo.save(sub);
    }

    @Override
    @Transactional
    public AssignmentSubmission gradeSubmission(Long submissionId, Double marksAwarded, String feedback) {
        AssignmentSubmission sub = subRepo.findById(submissionId).orElseThrow(() -> AppException.notFound("Submission not found"));
        sub.setMarksAwarded(marksAwarded);
        sub.setFeedback(feedback);
        sub.setStatus("GRADED");
        return subRepo.save(sub);
    }

    @Override
    public List<StudyMaterial> listStudyMaterials(Long classRoomId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return smRepo.findByClassRoomIdOrderByCreatedAtDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentClassId());
        }
        return classRoomId != null ? smRepo.findByClassRoomIdOrderByCreatedAtDesc(classRoomId)
                : smRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public StudyMaterial createStudyMaterial(Long classRoomId, Long subjectId, String chapterName, String title,
                                             String materialType, String externalUrl, String description, MultipartFile file) {
        UserPrincipal p = tenant.current();
        String path = (file != null && !file.isEmpty()) ? fileValidator.storeValidatedFile(file, "lms/" + p.getSchoolId()) : null;
        return smRepo.save(StudyMaterial.builder()
                .schoolId(p.getSchoolId()).classRoomId(classRoomId).subjectId(subjectId)
                .teacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L))
                .chapterName(chapterName).title(title)
                .materialType(materialType != null ? materialType : "NOTES")
                .filePath(path).externalUrl(externalUrl).description(description).build());
    }
}
