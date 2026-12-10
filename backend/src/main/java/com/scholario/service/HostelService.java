package com.scholario.service;

import com.scholario.entity.*;
import java.time.LocalDate;
import java.util.List;

public interface HostelService {
    List<Hostel> listHostels();
    Hostel createHostel(Hostel h);
    List<HostelRoom> listHostelRooms(Long hostelId);
    HostelRoom createHostelRoom(HostelRoom r);
    List<RoomAllocation> listRoomAllocations();
    RoomAllocation allocateRoom(Long roomId, Long studentId, String bedNumber);
    RoomAllocation vacateRoom(Long allocationId);
    List<HostelAttendance> listHostelAttendance(LocalDate date);
    HostelAttendance markHostelAttendance(HostelAttendance ha);
    List<HostelComplaint> listHostelComplaints();
    HostelComplaint createHostelComplaint(HostelComplaint hc);
    HostelComplaint resolveHostelComplaint(Long id, String status, String resolutionNotes);
}
