import React, { useEffect, useState } from "react";
import { CheckSquare } from "lucide-react";
import { getData, postData } from "../../services/api";
import { EmptyState, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

export function AttendanceFeature() {
  const { user, notify } = useAuth();
  const [classes, setClasses] = useState<{ id: number; name: string }[]>([]);
  const [sections, setSections] = useState<{ id: number; classRoomId: number; name: string }[]>([]);
  const [classId, setClassId] = useState("2");
  const [sectionId, setSectionId] = useState("2");
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [students, setStudents] = useState<{ id: number; fullName: string; admissionNumber: string; rollNumber?: number }[]>([]);
  const [marksMap, setMarksMap] = useState<Record<number, string>>({});
  const [history, setHistory] = useState<{ id: number; studentId: number; attendanceDate: string; status: string; remarks?: string }[]>([]);

  const isMarker = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER"].includes(user?.role || "");

  useEffect(() => {
    if (isMarker) {
      getData<typeof classes>("/academics/classes").then(setClasses).catch(() => {});
      getData<typeof sections>("/academics/sections").then(setSections).catch(() => {});
    } else {
      getData<typeof history>("/attendance").then(setHistory).catch(() => {});
    }
  }, [isMarker]);

  const loadRoster = () => {
    Promise.all([
      getData<PagedResponse<typeof students[0]>>(`/students?classId=${classId}&sectionId=${sectionId}&size=100`),
      getData<typeof history>(`/attendance?sectionId=${sectionId}&date=${date}`),
    ]).then(([stuRes, attRes]) => {
      setStudents(stuRes.content);
      const next: Record<number, string> = {};
      stuRes.content.forEach((s) => { next[s.id] = "PRESENT"; });
      attRes.forEach((a) => { next[a.studentId] = a.status; });
      setMarksMap(next);
      setHistory(attRes);
    }).catch((er) => notify("error", er.message));
  };

  useEffect(() => { if (isMarker) loadRoster(); }, [classId, sectionId, date, isMarker]);

  const saveBulk = () => {
    const records = students.map((s) => ({ studentId: s.id, status: marksMap[s.id] || "PRESENT", remarks: "" }));
    postData("/attendance/bulk", { classRoomId: Number(classId), sectionId: Number(sectionId), attendanceDate: date, records })
      .then(() => { notify("success", "Attendance saved & parents notified for absences"); loadRoster(); })
      .catch((er) => notify("error", er.message));
  };

  return (
    <div className="space-y-6">
      {isMarker ? (
        <Panel
          title="Daily Student Attendance"
          subtitle="Select Class, Section & Date — prevents duplicate records per student/date"
          actions={
            <div className="flex flex-wrap gap-2">
              <select value={classId} onChange={(e) => setClassId(e.target.value)} className="px-3 py-1.5 border rounded-xl text-xs bg-white">
                {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <select value={sectionId} onChange={(e) => setSectionId(e.target.value)} className="px-3 py-1.5 border rounded-xl text-xs bg-white">
                {sections.filter((s) => s.classRoomId === Number(classId)).map((s) => <option key={s.id} value={s.id}>Sec {s.name}</option>)}
              </select>
              <input type="date" value={date} onChange={(e) => setDate(e.target.value)} className="px-3 py-1.5 border rounded-xl text-xs" />
              <button onClick={saveBulk} disabled={students.length === 0} className="px-4 py-1.5 rounded-xl bg-blue-600 text-white text-xs font-semibold inline-flex items-center gap-1.5">
                <CheckSquare className="w-3.5 h-3.5" /> Save Attendance
              </button>
            </div>
          }
        >
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-500 border-b">
                <th className="py-2">Roll</th><th className="py-2">Adm No</th><th className="py-2">Student Name</th><th className="py-2">Attendance Status</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {students.map((s) => (
                <tr key={s.id}>
                  <td className="py-2.5 text-xs">{s.rollNumber ?? "-"}</td>
                  <td className="py-2.5 font-mono text-xs">{s.admissionNumber}</td>
                  <td className="py-2.5 font-medium">{s.fullName}</td>
                  <td className="py-2.5">
                    <div className="flex flex-wrap gap-1.5">
                      {["PRESENT", "ABSENT", "LATE", "HALF_DAY", "APPROVED_LEAVE"].map((st) => (
                        <button
                          key={st}
                          type="button"
                          onClick={() => setMarksMap({ ...marksMap, [s.id]: st })}
                          className={`px-2.5 py-1 rounded-lg text-xs font-medium border ${
                            marksMap[s.id] === st ? "bg-blue-600 text-white border-blue-600" : "bg-white text-slate-600 hover:bg-slate-50"
                          }`}
                        >
                          {st.replace("_", " ")}
                        </button>
                      ))}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {students.length === 0 && <EmptyState message="No students enrolled in this section." />}
        </Panel>
      ) : (
        <Panel title="Attendance History" subtitle="Live attendance log">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-500 border-b">
                <th className="py-2">Date</th><th className="py-2">Student ID</th><th className="py-2">Status</th><th className="py-2">Remarks</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {history.map((h) => (
                <tr key={h.id}>
                  <td className="py-2.5 text-xs font-mono">{h.attendanceDate}</td>
                  <td className="py-2.5 text-xs">#{h.studentId}</td>
                  <td className="py-2.5"><StatusBadge status={h.status} /></td>
                  <td className="py-2.5 text-xs text-slate-500">{h.remarks || "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
          {history.length === 0 && <EmptyState message="No attendance records recorded yet." />}
        </Panel>
      )}
    </div>
  );
}
