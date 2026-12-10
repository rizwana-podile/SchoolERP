import React, { useEffect, useState } from "react";
import { ArrowUpRight, Download, Edit3, History, Link2, Plus, Search, Upload } from "lucide-react";
import { downloadBinary, getData, patchData, postData, postMultipart, putData } from "../../services/api";
import { ConfirmDialog, EmptyState, Modal, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

interface Student {
  id: number;
  admissionNumber: string;
  studentCode: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  bloodGroup?: string;
  phone?: string;
  email?: string;
  address?: string;
  emergencyContact?: string;
  currentClassId: number;
  currentSectionId: number;
  rollNumber?: number;
  medicalNotes?: string | null;
  status: string;
}

export function StudentsParentsFeature() {
  const { user, notify } = useAuth();
  const [students, setStudents] = useState<Student[]>([]);
  const [parents, setParents] = useState<{ id: number; fullName: string; email: string; phone: string; occupation?: string }[]>([]);
  const [classes, setClasses] = useState<{ id: number; name: string }[]>([]);
  const [sections, setSections] = useState<{ id: number; classRoomId: number; name: string }[]>([]);
  const [years, setYears] = useState<{ id: number; name: string; current: boolean }[]>([]);
  const [q, setQ] = useState("");
  const [classFilter, setClassFilter] = useState("");
  const [createOpen, setCreateOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<Student | null>(null);
  const [withdrawTarget, setWithdrawTarget] = useState<Student | null>(null);
  const [historyTarget, setHistoryTarget] = useState<Student | null>(null);
  const [enrollments, setEnrollments] = useState<{ id: number; academicYearId: number; classRoomId: number; sectionId: number; enrollmentStatus: string }[]>([]);
  const [studentDocs, setStudentDocs] = useState<{ id: number; documentType: string; fileName: string }[]>([]);
  const [promoteOpen, setPromoteOpen] = useState(false);
  const [selectedIds, setSelectedIds] = useState<number[]>([]);
  const [linkForm, setLinkForm] = useState({ studentId: "", parentId: "", relationship: "GUARDIAN" });
  const [promoteForm, setPromoteForm] = useState({ targetAcademicYearId: "", targetClassRoomId: "", targetSectionId: "" });
  const [form, setForm] = useState({
    fullName: "", dateOfBirth: "2011-07-20", gender: "MALE", bloodGroup: "B+",
    phone: "", email: "", address: "", emergencyContact: "",
    classRoomId: "", sectionId: "", rollNumber: "10", medicalNotes: "",
    parentName: "", parentEmail: "", parentPhone: "",
  });

  const canManage = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "RECEPTIONIST"].includes(user?.role || "");
  const canPromote = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL"].includes(user?.role || "");

  const load = () => {
    const params = new URLSearchParams({ page: "0", size: "50" });
    if (q) params.set("q", q);
    if (classFilter) params.set("classId", classFilter);
    getData<PagedResponse<Student>>(`/students?${params.toString()}`)
      .then((res) => {
        setStudents(res.content);
        if (res.content.length && !linkForm.studentId) setLinkForm((f) => ({ ...f, studentId: String(res.content[0].id) }));
      })
      .catch((e) => notify("error", e.message));
  };

  useEffect(() => {
    load();
    getData<typeof classes>("/academics/classes").then((c) => {
      setClasses(c);
      if (c.length) {
        setForm((f) => ({ ...f, classRoomId: String(c[0].id) }));
        setPromoteForm((f) => ({ ...f, targetClassRoomId: String(c[0].id) }));
      }
    }).catch(() => {});
    getData<typeof sections>("/academics/sections").then((s) => {
      setSections(s);
      if (s.length) {
        setForm((f) => ({ ...f, sectionId: String(s[0].id) }));
        setPromoteForm((f) => ({ ...f, targetSectionId: String(s[0].id) }));
      }
    }).catch(() => {});
    getData<typeof years>("/academics/years").then((y) => {
      setYears(y);
      if (y.length) setPromoteForm((f) => ({ ...f, targetAcademicYearId: String(y[0].id) }));
    }).catch(() => {});
    if (canManage) {
      getData<typeof parents>("/parents").then((p) => {
        setParents(p);
        if (p.length) setLinkForm((f) => ({ ...f, parentId: String(p[0].id) }));
      }).catch(() => {});
    }
  }, []);

  const openHistory = (s: Student) => {
    setHistoryTarget(s);
    getData<typeof enrollments>(`/students/${s.id}/enrollments`).then(setEnrollments).catch(() => setEnrollments([]));
    getData<typeof studentDocs>(`/students/${s.id}/documents`).then(setStudentDocs).catch(() => setStudentDocs([]));
  };

  const classMap = Object.fromEntries(classes.map((c) => [c.id, c.name]));
  const sectionMap = Object.fromEntries(sections.map((s) => [s.id, s.name]));

  return (
    <div className="space-y-6">
      <Panel
        title={user?.role === "PARENT" ? "My Linked Children" : "Student Information System"}
        subtitle="Real-time database records with school isolation & medical note privacy"
        actions={
          <>
            {canPromote && selectedIds.length > 0 && (
              <button onClick={() => setPromoteOpen(true)} className="px-3.5 py-2 rounded-xl bg-indigo-600 text-white text-xs font-semibold inline-flex items-center gap-1.5">
                <ArrowUpRight className="w-4 h-4" /> Promote ({selectedIds.length})
              </button>
            )}
            {canManage && (
              <button onClick={() => setCreateOpen(true)} className="px-3.5 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold inline-flex items-center gap-1.5">
                <Plus className="w-4 h-4" /> Register Student
              </button>
            )}
          </>
        }
      >
        {user?.role !== "PARENT" && user?.role !== "STUDENT" && (
          <div className="flex flex-wrap gap-2 mb-4">
            <div className="relative flex-1 min-w-[220px]">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              <input
                placeholder="Search by name, admission no, or student code..."
                value={q}
                onChange={(e) => setQ(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && load()}
                className="w-full pl-9 pr-3 py-2 text-sm border rounded-xl"
              />
            </div>
            <select value={classFilter} onChange={(e) => setClassFilter(e.target.value)} className="px-3 py-2 text-sm border rounded-xl bg-white">
              <option value="">All Classes</option>
              {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <button onClick={load} className="px-4 py-2 rounded-xl bg-blue-50 text-blue-700 text-sm font-semibold">Filter</button>
          </div>
        )}

        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-500 border-b">
                {canPromote && <th className="py-2 pr-2">Sel</th>}
                <th className="py-2 pr-3">Adm / Code</th>
                <th className="py-2 pr-3">Student</th>
                <th className="py-2 pr-3">Class & Sec</th>
                <th className="py-2 pr-3">Roll</th>
                <th className="py-2 pr-3">Medical Notes</th>
                <th className="py-2 pr-3">Status</th>
                <th className="py-2 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {students.map((s) => (
                <tr key={s.id} className="hover:bg-slate-50/60">
                  {canPromote && (
                    <td className="py-3 pr-2">
                      <input
                        type="checkbox"
                        checked={selectedIds.includes(s.id)}
                        onChange={(e) =>
                          setSelectedIds((prev) => (e.target.checked ? [...prev, s.id] : prev.filter((x) => x !== s.id)))
                        }
                      />
                    </td>
                  )}
                  <td className="py-3 pr-3 font-mono text-xs">
                    <div className="font-semibold">{s.admissionNumber}</div>
                    <div className="text-slate-400">{s.studentCode}</div>
                  </td>
                  <td className="py-3 pr-3">
                    <div className="font-semibold">{s.fullName}</div>
                    <div className="text-xs text-slate-500">{s.gender} • DOB {s.dateOfBirth} • {s.bloodGroup || "-"}</div>
                  </td>
                  <td className="py-3 pr-3 text-xs font-medium">
                    {classMap[s.currentClassId] || `Class #${s.currentClassId}`} - {sectionMap[s.currentSectionId] || `Sec #${s.currentSectionId}`}
                  </td>
                  <td className="py-3 pr-3 text-xs">{s.rollNumber ?? "-"}</td>
                  <td className="py-3 pr-3 text-xs text-slate-500">{s.medicalNotes || "Restricted / None"}</td>
                  <td className="py-3 pr-3"><StatusBadge status={s.status} /></td>
                  <td className="py-3 text-right space-x-1 whitespace-nowrap">
                    <button onClick={() => openHistory(s)} className="px-2 py-1 rounded-lg border text-xs inline-flex items-center gap-1">
                      <History className="w-3.5 h-3.5" /> History
                    </button>
                    <button
                      onClick={() => downloadBinary(`/students/${s.id}/id-card/pdf`, `id-card-${s.admissionNumber}.pdf`)}
                      className="px-2 py-1 rounded-lg border text-xs inline-flex items-center gap-1 hover:bg-blue-50 text-blue-700"
                    >
                      <Download className="w-3.5 h-3.5" /> ID
                    </button>
                    {canManage && (
                      <button onClick={() => setEditTarget(s)} className="px-2 py-1 rounded-lg border text-xs inline-flex items-center gap-1">
                        <Edit3 className="w-3.5 h-3.5" /> Edit
                      </button>
                    )}
                    {canPromote && s.status === "ACTIVE" && (
                      <button
                        onClick={() => setWithdrawTarget(s)}
                        className="px-2 py-1 rounded-lg border border-rose-200 text-rose-600 text-xs"
                      >
                        Withdraw
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {students.length === 0 && <EmptyState message="No students matched your query." />}
        </div>
      </Panel>

      {canManage && (
        <Panel title="Parent / Guardian Linking" subtitle="Associate parents to student records for portal access">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/parents/link", {
                studentId: Number(linkForm.studentId),
                parentId: Number(linkForm.parentId),
                relationship: linkForm.relationship,
              }).then(() => notify("success", "Parent linked to student")).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-4 gap-3 text-xs"
          >
            <select value={linkForm.studentId} onChange={(e) => setLinkForm({ ...linkForm, studentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {students.map((s) => <option key={s.id} value={s.id}>{s.fullName} ({s.admissionNumber})</option>)}
            </select>
            <select value={linkForm.parentId} onChange={(e) => setLinkForm({ ...linkForm, parentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {parents.map((p) => <option key={p.id} value={p.id}>{p.fullName} ({p.email})</option>)}
            </select>
            <select value={linkForm.relationship} onChange={(e) => setLinkForm({ ...linkForm, relationship: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              <option value="MOTHER">Mother</option><option value="FATHER">Father</option><option value="GUARDIAN">Guardian</option>
            </select>
            <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1">
              <Link2 className="w-3.5 h-3.5" /> Link Parent
            </button>
          </form>
        </Panel>
      )}

      <Modal open={createOpen} title="Register New Student" onClose={() => setCreateOpen(false)}>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/students", {
              ...form,
              classRoomId: Number(form.classRoomId),
              sectionId: Number(form.sectionId),
              rollNumber: Number(form.rollNumber),
            }).then(() => {
              notify("success", "Student registered");
              setCreateOpen(false);
              load();
            }).catch((er) => notify("error", er.message));
          }}
          className="space-y-3 text-sm"
        >
          <div className="grid sm:grid-cols-2 gap-3">
            <input required placeholder="Full Name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input required type="date" value={form.dateOfBirth} onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              <option value="MALE">Male</option><option value="FEMALE">Female</option><option value="OTHER">Other</option>
            </select>
            <input placeholder="Blood Group" value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input placeholder="Student Email (optional login)" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <select value={form.classRoomId} onChange={(e) => setForm({ ...form, classRoomId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <select value={form.sectionId} onChange={(e) => setForm({ ...form, sectionId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {sections.filter((s) => s.classRoomId === Number(form.classRoomId)).map((s) => <option key={s.id} value={s.id}>Sec {s.name}</option>)}
            </select>
            <input placeholder="Parent Name" value={form.parentName} onChange={(e) => setForm({ ...form, parentName: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input placeholder="Parent Email" value={form.parentEmail} onChange={(e) => setForm({ ...form, parentEmail: e.target.value })} className="px-3 py-2 border rounded-xl" />
          </div>
          <input placeholder="Medical / Emergency Notes" value={form.medicalNotes} onChange={(e) => setForm({ ...form, medicalNotes: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
          <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white font-semibold">Register Student</button>
        </form>
      </Modal>

      <Modal open={!!editTarget} title={`Edit Student: ${editTarget?.fullName || ""}`} onClose={() => setEditTarget(null)}>
        {editTarget && (
          <form
            onSubmit={(e) => {
              e.preventDefault();
              putData(`/students/${editTarget.id}`, {
                fullName: editTarget.fullName,
                dateOfBirth: editTarget.dateOfBirth,
                gender: editTarget.gender,
                bloodGroup: editTarget.bloodGroup,
                phone: editTarget.phone,
                email: editTarget.email,
                address: editTarget.address,
                emergencyContact: editTarget.emergencyContact,
                classRoomId: editTarget.currentClassId,
                sectionId: editTarget.currentSectionId,
                rollNumber: editTarget.rollNumber,
                medicalNotes: editTarget.medicalNotes,
              }).then(() => {
                notify("success", "Student profile updated");
                setEditTarget(null);
                load();
              }).catch((er) => notify("error", er.message));
            }}
            className="space-y-3 text-sm"
          >
            <div className="grid sm:grid-cols-2 gap-3">
              <input required value={editTarget.fullName} onChange={(e) => setEditTarget({ ...editTarget, fullName: e.target.value })} className="px-3 py-2 border rounded-xl" />
              <input value={editTarget.phone || ""} onChange={(e) => setEditTarget({ ...editTarget, phone: e.target.value })} placeholder="Phone" className="px-3 py-2 border rounded-xl" />
              <input value={editTarget.address || ""} onChange={(e) => setEditTarget({ ...editTarget, address: e.target.value })} placeholder="Address" className="px-3 py-2 border rounded-xl" />
              <input type="number" value={editTarget.rollNumber ?? 1} onChange={(e) => setEditTarget({ ...editTarget, rollNumber: Number(e.target.value) })} placeholder="Roll No" className="px-3 py-2 border rounded-xl" />
            </div>
            <input value={editTarget.medicalNotes || ""} onChange={(e) => setEditTarget({ ...editTarget, medicalNotes: e.target.value })} placeholder="Medical notes" className="w-full px-3 py-2 border rounded-xl" />
            <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white font-semibold">Save Changes</button>
          </form>
        )}
      </Modal>

      <Modal open={!!historyTarget} title={`Academic History & Docs: ${historyTarget?.fullName || ""}`} onClose={() => setHistoryTarget(null)}>
        <div className="space-y-4 text-xs">
          <div>
            <div className="font-bold uppercase text-slate-500 mb-2">Enrollment History</div>
            {enrollments.map((en) => (
              <div key={en.id} className="p-2.5 rounded-xl border mb-1.5 flex justify-between">
                <span>Year #{en.academicYearId} • {classMap[en.classRoomId] || en.classRoomId} - {sectionMap[en.sectionId] || en.sectionId}</span>
                <StatusBadge status={en.enrollmentStatus} />
              </div>
            ))}
          </div>
          <div>
            <div className="flex justify-between items-center mb-2">
              <span className="font-bold uppercase text-slate-500">Uploaded Documents</span>
              {canManage && historyTarget && (
                <label className="px-2.5 py-1 rounded-lg bg-blue-50 text-blue-700 font-semibold cursor-pointer inline-flex items-center gap-1">
                  <Upload className="w-3.5 h-3.5" /> Upload
                  <input
                    type="file"
                    className="hidden"
                    onChange={(e) => {
                      const f = e.target.files?.[0];
                      if (!f) return;
                      const fd = new FormData();
                      fd.append("documentType", "ID_PROOF");
                      fd.append("file", f);
                      postMultipart(`/students/${historyTarget.id}/documents`, fd).then(() => openHistory(historyTarget));
                    }}
                  />
                </label>
              )}
            </div>
            {studentDocs.map((d) => <div key={d.id} className="p-2 rounded-lg bg-slate-50 mb-1">{d.documentType} — {d.fileName}</div>)}
            {studentDocs.length === 0 && <p className="text-slate-400">No documents uploaded.</p>}
          </div>
        </div>
      </Modal>

      <Modal open={promoteOpen} title="Promote Selected Students" onClose={() => setPromoteOpen(false)}>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/students/promote", {
              studentIds: selectedIds,
              targetAcademicYearId: Number(promoteForm.targetAcademicYearId),
              targetClassRoomId: Number(promoteForm.targetClassRoomId),
              targetSectionId: Number(promoteForm.targetSectionId),
            }).then(() => {
              notify("success", "Students promoted & academic history preserved!");
              setPromoteOpen(false);
              setSelectedIds([]);
              load();
            }).catch((er) => notify("error", er.message));
          }}
          className="space-y-3 text-sm"
        >
          <select value={promoteForm.targetAcademicYearId} onChange={(e) => setPromoteForm({ ...promoteForm, targetAcademicYearId: e.target.value })} className="w-full px-3 py-2 border rounded-xl bg-white">
            {years.map((y) => <option key={y.id} value={y.id}>{y.name} {y.current ? "(Current)" : ""}</option>)}
          </select>
          <div className="grid grid-cols-2 gap-3">
            <select value={promoteForm.targetClassRoomId} onChange={(e) => setPromoteForm({ ...promoteForm, targetClassRoomId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <select value={promoteForm.targetSectionId} onChange={(e) => setPromoteForm({ ...promoteForm, targetSectionId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {sections.map((s) => <option key={s.id} value={s.id}>Sec {s.name}</option>)}
            </select>
          </div>
          <button className="w-full py-2.5 rounded-xl bg-indigo-600 text-white font-semibold">Promote {selectedIds.length} Student(s)</button>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!withdrawTarget}
        title="Confirm Student Withdrawal"
        message={`Mark ${withdrawTarget?.fullName} (${withdrawTarget?.admissionNumber}) as WITHDRAWN? Historical academic records will be preserved.`}
        confirmLabel="Withdraw Student"
        onCancel={() => setWithdrawTarget(null)}
        onConfirm={() => {
          if (!withdrawTarget) return;
          patchData(`/students/${withdrawTarget.id}/status`, { status: "WITHDRAWN" })
            .then(() => { notify("success", "Student withdrawn"); setWithdrawTarget(null); load(); })
            .catch((er) => notify("error", er.message));
        }}
      />
    </div>
  );
}
