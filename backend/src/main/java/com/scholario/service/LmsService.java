package com.scholario.service;

import com.scholario.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LmsService {
    List<Homework> listHomework(Long sectionId);
    Homework createHomework(Homework hw);

    List<Assignment> listAssignments(Long sectionId);
    Assignment createAssignment(Assignment a);
    List<AssignmentSubmission> listSubmissions(Long assignmentId);
    AssignmentSubmission submitAssignment(Long assignmentId, String submissionText, MultipartFile file);
    AssignmentSubmission gradeSubmission(Long submissionId, Double marksAwarded, String feedback);

    List<StudyMaterial> listStudyMaterials(Long classRoomId);
    StudyMaterial createStudyMaterial(Long classRoomId, Long subjectId, String chapterName, String title,
                                      String materialType, String externalUrl, String description, MultipartFile file);
}
