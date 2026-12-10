package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.service.HostelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HostelServiceImpl implements HostelService {

    private final HostelRepository hostelRepo;
    private final HostelRoomRepository roomRepo;
    private final RoomAllocationRepository allocRepo;
    private final HostelAttendanceRepository hostelAttRepo;
    private final HostelComplaintRepository complaintRepo;
    private final StudentRepository studentRepo;
    private final TenantAccessHelper tenant;

    @Override public List<Hostel> listHostels() { return hostelRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Hostel createHostel(Hostel h) { h.setSchoolId(tenant.current().getSchoolId()); return hostelRepo.save(h); }
    @Override public List<HostelRoom> listHostelRooms(Long hostelId) {
        return hostelId != null ? roomRepo.findByHostelIdOrderByRoomNumberAsc(hostelId)
                : roomRepo.findBySchoolIdOrderByRoomNumberAsc(tenant.current().getSchoolId());
    }
    @Override @Transactional public HostelRoom createHostelRoom(HostelRoom r) { r.setSchoolId(tenant.current().getSchoolId()); return roomRepo.save(r); }
    @Override public List<RoomAllocation> listRoomAllocations() { return allocRepo.findBySchoolIdOrderByAllocatedAtDesc(tenant.current().getSchoolId()); }

    @Override
    @Transactional
    public RoomAllocation allocateRoom(Long roomId, Long studentId, String bedNumber) {
        HostelRoom room = roomRepo.findById(roomId).orElseThrow(() -> AppException.notFound("Hostel room not found"));
        tenant.assertSchoolMatch(room.getSchoolId());
        Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(stu.getSchoolId());
        if (allocRepo.existsByStudentIdAndStatus(studentId, "ACTIVE")) {
            throw AppException.conflict("Student already has an active hostel room allocation");
        }
        if (room.getOccupiedCount() >= room.getCapacity()) {
            throw AppException.conflict("Hostel room " + room.getRoomNumber() + " is at full capacity");
        }
        room.setOccupiedCount(room.getOccupiedCount() + 1);
        room.setStatus(room.getOccupiedCount() >= room.getCapacity() ? "FULL" : "AVAILABLE");
        roomRepo.save(room);
        return allocRepo.save(RoomAllocation.builder()
                .schoolId(room.getSchoolId()).roomId(roomId).studentId(studentId)
                .bedNumber(bedNumber != null ? bedNumber : "BED-" + room.getOccupiedCount()).status("ACTIVE").build());
    }

    @Override
    @Transactional
    public RoomAllocation vacateRoom(Long allocationId) {
        RoomAllocation ra = allocRepo.findById(allocationId).orElseThrow(() -> AppException.notFound("Allocation not found"));
        tenant.assertSchoolMatch(ra.getSchoolId());
        if ("VACATED".equals(ra.getStatus())) return ra;
        ra.setStatus("VACATED");
        ra.setVacatedAt(Instant.now());
        HostelRoom room = roomRepo.findById(ra.getRoomId()).orElseThrow();
        room.setOccupiedCount(Math.max(0, room.getOccupiedCount() - 1));
        room.setStatus("AVAILABLE");
        roomRepo.save(room);
        return allocRepo.save(ra);
    }

    @Override public List<HostelAttendance> listHostelAttendance(LocalDate date) {
        return hostelAttRepo.findBySchoolIdAndAttendanceDate(tenant.current().getSchoolId(), date != null ? date : LocalDate.now());
    }
    @Override @Transactional public HostelAttendance markHostelAttendance(HostelAttendance ha) {
        Long sid = tenant.current().getSchoolId();
        HostelAttendance rec = hostelAttRepo.findByStudentIdAndAttendanceDate(ha.getStudentId(), ha.getAttendanceDate())
                .orElseGet(() -> HostelAttendance.builder().schoolId(sid).hostelId(ha.getHostelId()).studentId(ha.getStudentId()).attendanceDate(ha.getAttendanceDate()).build());
        rec.setStatus(ha.getStatus().toUpperCase());
        return hostelAttRepo.save(rec);
    }
    @Override public List<HostelComplaint> listHostelComplaints() { return complaintRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public HostelComplaint createHostelComplaint(HostelComplaint hc) { hc.setSchoolId(tenant.current().getSchoolId()); return complaintRepo.save(hc); }
    @Override @Transactional public HostelComplaint resolveHostelComplaint(Long id, String status, String resolutionNotes) {
        HostelComplaint hc = complaintRepo.findById(id).orElseThrow(() -> AppException.notFound("Complaint not found"));
        tenant.assertSchoolMatch(hc.getSchoolId());
        hc.setStatus(status.toUpperCase());
        hc.setResolutionNotes(resolutionNotes);
        return complaintRepo.save(hc);
    }
}
