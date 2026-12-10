package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.service.AcademicTimetableService;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AcademicTimetableServiceImpl implements AcademicTimetableService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AcademicYearRepository ayRepo;
    private final DepartmentRepository deptRepo;
    private final ClassRoomRepository classRepo;
    private final SectionRepository sectionRepo;
    private final SubjectRepository subjectRepo;
    private final ClassSubjectRepository classSubjRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final TimetableRepository ttRepo;
    private final TimetablePeriodRepository periodRepo;
    private final SchoolRepository schoolRepo;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;
    private final TenantAccessHelper tenant;

    @Override
    public List<AcademicYear> listAcademicYears(Long schoolId) {
        return ayRepo.findBySchoolIdOrderByStartDateDesc(tenant.resolveSchoolId(schoolId));
    }

    @Override
    @Transactional
    public AcademicYear createAcademicYear(AcademicYear ay) {
        Long sid = tenant.resolveSchoolId(ay.getSchoolId());
        ay.setSchoolId(sid);
        if (ay.isCurrent()) {
            ayRepo.findBySchoolIdOrderByStartDateDesc(sid).forEach(existing -> {
                if (existing.isCurrent()) { existing.setCurrent(false); ayRepo.save(existing); }
            });
        }
        return ayRepo.save(ay);
    }

    @Override
    @Transactional
    public AcademicYear activateAcademicYear(Long id) {
        AcademicYear ay = ayRepo.findById(id).orElseThrow(() -> AppException.notFound("Academic year not found"));
        tenant.assertSchoolMatch(ay.getSchoolId());
        ayRepo.findBySchoolIdOrderByStartDateDesc(ay.getSchoolId()).forEach(other -> {
            other.setCurrent(other.getId().equals(id));
            ayRepo.save(other);
        });
        return ayRepo.findById(id).orElseThrow();
    }

    @Override public List<Department> listDepartments() { return deptRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Department createDepartment(Department d) { d.setSchoolId(tenant.current().getSchoolId()); return deptRepo.save(d); }

    @Override public List<ClassRoom> listClasses(Long schoolId) { return classRepo.findBySchoolIdOrderByNumericLevelAsc(tenant.resolveSchoolId(schoolId)); }
    @Override @Transactional public ClassRoom createClass(ClassRoom c) {
        Long sid = tenant.resolveSchoolId(c.getSchoolId());
        c.setSchoolId(sid);
        if (c.getAcademicYearId() == null) {
            c.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        return classRepo.save(c);
    }

    @Override public List<Section> listSections(Long classRoomId) {
        return classRoomId != null ? sectionRepo.findByClassRoomIdOrderByNameAsc(classRoomId)
                : sectionRepo.findBySchoolIdOrderByClassRoomIdAscNameAsc(tenant.current().getSchoolId());
    }
    @Override @Transactional public Section createSection(Section s) {
        s.setSchoolId(tenant.current().getSchoolId());
        return sectionRepo.save(s);
    }

    @Override public List<Subject> listSubjects() { return subjectRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Subject createSubject(Subject s) {
        Long sid = tenant.current().getSchoolId();
        if (subjectRepo.existsBySchoolIdAndCode(sid, s.getCode().trim())) {
            throw AppException.conflict("Subject code already exists");
        }
        s.setSchoolId(sid);
        return subjectRepo.save(s);
    }

    @Override public List<ClassSubject> listClassSubjects(Long classRoomId) {
        return classRoomId != null ? classSubjRepo.findByClassRoomId(classRoomId)
                : classSubjRepo.findBySchoolId(tenant.current().getSchoolId());
    }
    @Override @Transactional public ClassSubject assignSubjectToClass(ClassSubject cs) {
        Long sid = tenant.current().getSchoolId();
        if (cs.getAcademicYearId() == null) {
            cs.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        if (classSubjRepo.existsByAcademicYearIdAndClassRoomIdAndSubjectId(cs.getAcademicYearId(), cs.getClassRoomId(), cs.getSubjectId())) {
            throw AppException.conflict("Subject already assigned to this class in current academic year");
        }
        cs.setSchoolId(sid);
        return classSubjRepo.save(cs);
    }

    @Override public List<Teacher> listTeachers() { return teacherRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Teacher createTeacher(Teacher t) {
        Long sid = tenant.current().getSchoolId();
        t.setSchoolId(sid);
        if (t.getUserId() == null && !userRepo.existsByEmail(t.getEmail().trim().toLowerCase())) {
            byte[] raw = new byte[9];
            SECURE_RANDOM.nextBytes(raw);
            String tempCred = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
            Role role = roleRepo.findByCode("TEACHER").orElseThrow();
            User u = userRepo.save(User.builder()
                    .schoolId(sid).fullName(t.getFullName()).email(t.getEmail().trim().toLowerCase())
                    .phone(t.getPhone()).passwordHash(encoder.encode(tempCred)).status("ACTIVE").roles(Set.of(role)).build());
            t.setUserId(u.getId());
        }
        return teacherRepo.save(t);
    }

    @Override public List<TeacherAssignment> listTeacherAssignments() { return taRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public TeacherAssignment assignTeacher(TeacherAssignment ta) {
        Long sid = tenant.current().getSchoolId();
        if (ta.getAcademicYearId() == null) {
            ta.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        if (taRepo.existsByAcademicYearIdAndSectionIdAndSubjectId(ta.getAcademicYearId(), ta.getSectionId(), ta.getSubjectId())) {
            throw AppException.conflict("A teacher is already assigned to this section and subject");
        }
        ta.setSchoolId(sid);
        return taRepo.save(ta);
    }

    @Override
    public List<TimetablePeriod> listTimetablePeriods(Long classRoomId, Long sectionId, Long teacherId) {
        Long sid = tenant.current().getSchoolId();
        if (teacherId != null) {
            return periodRepo.findBySchoolIdAndTeacherIdOrderByDayOfWeekAscPeriodNumberAsc(sid, teacherId);
        }
        if (sectionId != null) {
            AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid).orElse(null);
            if (ay == null) return List.of();
            return ttRepo.findByAcademicYearIdAndSectionId(ay.getId(), sectionId)
                    .map(tt -> periodRepo.findByTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(tt.getId()))
                    .orElse(List.of());
        }
        return List.of();
    }

    @Override
    @Transactional
    public TimetablePeriod addTimetablePeriod(TimetablePeriodRequest req) {
        Long sid = tenant.current().getSchoolId();
        AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid)
                .orElseThrow(() -> AppException.badRequest("No active academic year"));
        Timetable tt = ttRepo.findByAcademicYearIdAndSectionId(ay.getId(), req.sectionId())
                .orElseGet(() -> ttRepo.save(Timetable.builder()
                        .schoolId(sid).academicYearId(ay.getId())
                        .classRoomId(req.classRoomId()).sectionId(req.sectionId())
                        .title("Section Timetable").status("ACTIVE").build()));
        String day = req.dayOfWeek().trim().toUpperCase();
        if (periodRepo.existsByTimetableIdAndDayOfWeekAndPeriodNumber(tt.getId(), day, req.periodNumber())) {
            throw AppException.conflict("Period " + req.periodNumber() + " on " + day + " already exists for this section");
        }
        if (!req.breakPeriod() && req.teacherId() != null &&
                periodRepo.existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(sid, req.teacherId(), day, req.periodNumber())) {
            throw AppException.conflict("Teacher conflict: selected teacher already has a class in period " + req.periodNumber() + " on " + day);
        }
        if (!req.breakPeriod() && req.roomNumber() != null && !req.roomNumber().isBlank() &&
                periodRepo.existsBySchoolIdAndRoomNumberAndDayOfWeekAndPeriodNumber(sid, req.roomNumber().trim(), day, req.periodNumber())) {
            throw AppException.conflict("Classroom conflict: room " + req.roomNumber() + " is occupied during period " + req.periodNumber() + " on " + day);
        }
        return periodRepo.save(TimetablePeriod.builder()
                .schoolId(sid).timetableId(tt.getId()).dayOfWeek(day).periodNumber(req.periodNumber())
                .startTime(req.startTime()).endTime(req.endTime())
                .subjectId(req.subjectId()).teacherId(req.teacherId()).substituteTeacherId(req.substituteTeacherId())
                .roomNumber(req.roomNumber()).breakPeriod(req.breakPeriod()).build());
    }

    @Override
    @Transactional
    public void deleteTimetablePeriod(Long id) {
        TimetablePeriod tp = periodRepo.findById(id).orElseThrow(() -> AppException.notFound("Period not found"));
        tenant.assertSchoolMatch(tp.getSchoolId());
        periodRepo.delete(tp);
    }

    @Override
    public byte[] timetablePdf(Long classRoomId, Long sectionId) {
        Long sid = tenant.current().getSchoolId();
        School school = schoolRepo.findById(sid).orElse(null);
        List<TimetablePeriod> periods = listTimetablePeriods(classRoomId, sectionId, null);
        Map<Long, Subject> subjMap = new HashMap<>();
        subjectRepo.findBySchoolIdOrderByNameAsc(sid).forEach(s -> subjMap.put(s.getId(), s));
        Map<Long, Teacher> tMap = new HashMap<>();
        teacherRepo.findBySchoolIdOrderByFullNameAsc(sid).forEach(t -> tMap.put(t.getId(), t));

        List<String> headers = List.of("Day", "Period", "Time", "Subject", "Teacher", "Room");
        List<List<String>> rows = periods.stream().map(p -> List.of(
                p.getDayOfWeek(),
                String.valueOf(p.getPeriodNumber()),
                p.getStartTime() + " - " + p.getEndTime(),
                p.isBreakPeriod() ? "BREAK" : Optional.ofNullable(subjMap.get(p.getSubjectId())).map(Subject::getName).orElse("-"),
                p.isBreakPeriod() ? "-" : Optional.ofNullable(tMap.get(p.getTeacherId())).map(Teacher::getFullName).orElse("-"),
                p.getRoomNumber() != null ? p.getRoomNumber() : "-"
        )).toList();
        return PdfReportUtil.generateGenericTablePdf(school, "CLASS TIMETABLE", headers, rows);
    }
}
