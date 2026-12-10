import React, { useEffect, useState } from "react";
import { AlertTriangle, CheckSquare } from "lucide-react";
import { getData, patchData, postData } from "../../services/api";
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
  const [corrections, setCorrections] = useState<{ id: number; attendanceId: number; requestedStatus: string; reason: string; approvalStatus: string }[]>([]);
  const [summary, setSummary] = useState<{ totalDays: number; presentDays: number; percentage: number; lowAttendanceAlert: boolean } | null>(null);
  const [corrForm, setCorrForm] = useState({ attendanceId: "", requestedStatus: "APPROVED_LEAVE", reason: "" });

  const isMarker = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER"].includes(user?.role || "");
  const isApprover = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL"].includes(user?.role || "");

  const loadCorrections = () => {
    getData<typeof corrections>("/attendance/corrections").then(setCorrections).catch(() => {});
  };

  useEffect(() => {
    loadCorrections();
    if (isMarker) {
      getData<typeof classes>("/academics/classes").then(setClasses).catch(() => {});
      getData<typeof sections>("/academics/sections").then(setSections).catch(() => {});
    } else {
      getData<typeof history>("/attendance").then((rows) => {
        setHistory(rows);
        if (rows.length) {
          setCorrForm((f) => ({ ...f, attendanceId: String(rows[0].id) }));
          getData<NonNullable<typeof summary>>(`/attendance/summary/${rows[0].studentId}`).then(setSummary).catch(() => {});
        }
      }).catch(() => {});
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
      {summary && (
        <div className={`p-4 rounded-2xl border text-sm flex items-center justify-between ${summary.lowAttendanceAlert ? "bg-rose-50 border-rose-200 text-rose-800" : "bg-emerald-50 border-emerald-200 text-emerald-800"}`}>
          <div className="flex items-center gap-2 font-semibold">
            {summary.lowAttendanceAlert && <AlertTriangle className="w-4 h-4" />}
            Attendance Rate: {summary.percentage}% ({summary.presentDays}/{summary.totalDays} days present)
          </div>
          {summary.lowAttendanceAlert && <span className="text-xs font-bold">Low Attendance Alert (&lt;75%)</span>}
        </div>
      )}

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
                <th className="py-2">ID</th><th className="py-2">Date</th><th className="py-2">Student ID</th><th className="py-2">Status</th><th className="py-2">Remarks</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {history.map((h) => (
                <tr key={h.id}>
                  <td className="py-2.5 text-xs">#{h.id}</td>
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

      <Panel title="Attendance Correction Requests" subtitle="Submit or approve attendance status corrections">
        {history.length > 0 && (
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/attendance/corrections", {
                attendanceId: Number(corrForm.attendanceId || history[0]?.id),
                requestedStatus: corrForm.requestedStatus,
                reason: corrForm.reason,
              }).then(() => {
                notify("success", "Correction request submitted");
                setCorrForm({ ...corrForm, reason: "" });
                loadCorrections();
              }).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-4 gap-2 mb-4 text-xs"
          >
            <select value={corrForm.attendanceId || history[0]?.id} onChange={(e) => setCorrForm({ ...corrForm, attendanceId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              {history.map((h) => <option key={h.id} value={h.id}>Record #{h.id} ({h.attendanceDate} - {h.status})</option>)}
            </select>
            <select value={corrForm.requestedStatus} onChange={(e) => setCorrForm({ ...corrForm, requestedStatus: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              <option value="PRESENT">Present</option><option value="APPROVED_LEAVE">Approved Leave</option><option value="HALF_DAY">Half Day</option>
            </select>
            <input required placeholder="Reason for correction" value={corrForm.reason} onChange={(e) => setCorrForm({ ...corrForm, reason: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Request Correction</button>
          </form>
        )}
        <div className="space-y-2 text-xs">
          {corrections.map((c) => (
            <div key={c.id} className="p-2.5 rounded-xl border flex justify-between items-center">
              <span>Attendance #{c.attendanceId} → <b>{c.requestedStatus}</b> ({c.reason})</span>
              <div className="flex items-center gap-2">
                <StatusBadge status={c.approvalStatus} />
                {isApprover && c.approvalStatus === "PENDING" && (
                  <>
                    <button onClick={() => patchData(`/attendance/corrections/${c.id}`, { decision: "APPROVED" }).then(loadCorrections)} className="px-2 py-0.5 rounded bg-emerald-600 text-white">Approve</button>
                    <button onClick={() => patchData(`/attendance/corrections/${c.id}`, { decision: "REJECTED" }).then(loadCorrections)} className="px-2 py-0.5 rounded bg-rose-600 text-white">Reject</button>
                  </>
                )}
              </div>
            </div>
          ))}
          {corrections.length === 0 && <EmptyState message="No correction requests." />}
        </div>
      </Panel>
    </div>
  );
}
