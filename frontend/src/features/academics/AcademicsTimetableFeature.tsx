import React, { useEffect, useState } from "react";
import { Download, Plus, Trash2 } from "lucide-react";
import { deleteData, downloadBinary, getData, patchData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function AcademicsTimetableFeature() {
  const { user, notify } = useAuth();
  const [years, setYears] = useState<{ id: number; name: string; current: boolean; status: string }[]>([]);
  const [classes, setClasses] = useState<{ id: number; name: string; numericLevel: number }[]>([]);
  const [sections, setSections] = useState<{ id: number; classRoomId: number; name: string; roomNumber: string }[]>([]);
  const [subjects, setSubjects] = useState<{ id: number; code: string; name: string; maxMarks: number }[]>([]);
  const [teachers, setTeachers] = useState<{ id: number; fullName: string; employeeCode: string }[]>([]);
  const [assignments, setAssignments] = useState<{ id: number; teacherId: number; classRoomId: number; sectionId: number; subjectId: number }[]>([]);
  const [periods, setPeriods] = useState<{ id: number; dayOfWeek: string; periodNumber: number; startTime: string; endTime: string; subjectId: number; teacherId: number; roomNumber: string; breakPeriod: boolean }[]>([]);
  const [selClass, setSelClass] = useState("");
  const [selSection, setSelSection] = useState("");
  const [ttForm, setTtForm] = useState({ dayOfWeek: "WEDNESDAY", periodNumber: "1", startTime: "08:00", endTime: "08:50", subjectId: "", teacherId: "", roomNumber: "R-201", breakPeriod: false });
  const [newClass, setNewClass] = useState({ name: "", numericLevel: "12" });
  const [newSection, setNewSection] = useState({ classRoomId: "", name: "", roomNumber: "R-301", capacity: "40" });
  const [newSubject, setNewSubject] = useState({ code: "", name: "", maxMarks: "100", passingMarks: "35" });
  const [assignForm, setAssignForm] = useState({ teacherId: "", classRoomId: "", sectionId: "", subjectId: "" });

  const isAdmin = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL"].includes(user?.role || "");

  const loadMeta = () => {
    getData<typeof years>("/academics/years").then(setYears).catch(() => {});
    getData<typeof classes>("/academics/classes").then((c) => {
      setClasses(c);
      if (c.length) {
        if (!selClass) setSelClass(String(c[c.length - 1].id));
        setNewSection((f) => ({ ...f, classRoomId: f.classRoomId || String(c[0].id) }));
        setAssignForm((f) => ({ ...f, classRoomId: f.classRoomId || String(c[0].id) }));
      }
    }).catch(() => {});
    getData<typeof sections>("/academics/sections").then((s) => {
      setSections(s);
      if (s.length) {
        if (!selSection) setSelSection(String(s[s.length - 1].id));
        setAssignForm((f) => ({ ...f, sectionId: f.sectionId || String(s[0].id) }));
      }
    }).catch(() => {});
    getData<typeof subjects>("/academics/subjects").then((sub) => {
      setSubjects(sub);
      if (sub.length) {
        setTtForm((f) => ({ ...f, subjectId: String(sub[0].id) }));
        setAssignForm((f) => ({ ...f, subjectId: f.subjectId || String(sub[0].id) }));
      }
    }).catch(() => {});
    getData<typeof teachers>("/teachers").then((t) => {
      setTeachers(t);
      if (t.length) {
        setTtForm((f) => ({ ...f, teacherId: String(t[0].id) }));
        setAssignForm((f) => ({ ...f, teacherId: f.teacherId || String(t[0].id) }));
      }
    }).catch(() => {});
    getData<typeof assignments>("/teachers/assignments").then(setAssignments).catch(() => {});
  };

  useEffect(() => { loadMeta(); }, []);

  const loadTimetable = () => {
    if (!selSection) return;
    getData<typeof periods>(`/timetables/periods?classRoomId=${selClass}&sectionId=${selSection}`)
      .then(setPeriods)
      .catch(() => {});
  };

  useEffect(() => { loadTimetable(); }, [selClass, selSection]);

  const subjMap = Object.fromEntries(subjects.map((s) => [s.id, s.name]));
  const teacherMap = Object.fromEntries(teachers.map((t) => [t.id, t.fullName]));
  const classMap = Object.fromEntries(classes.map((c) => [c.id, c.name]));
  const sectionMap = Object.fromEntries(sections.map((s) => [s.id, s.name]));

  return (
    <div className="space-y-6">
      <Panel
        title="Weekly Timetable & Conflict-Free Scheduler"
        subtitle="Detects teacher double-booking, classroom conflicts, and duplicate period slots"
        actions={
          <>
            <select value={selClass} onChange={(e) => setSelClass(e.target.value)} className="px-3 py-1.5 border rounded-xl text-xs bg-white">
              {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <select value={selSection} onChange={(e) => setSelSection(e.target.value)} className="px-3 py-1.5 border rounded-xl text-xs bg-white">
              {sections.filter((s) => !selClass || s.classRoomId === Number(selClass)).map((s) => <option key={s.id} value={s.id}>Section {s.name}</option>)}
            </select>
            {selSection && (
              <button
                onClick={() => downloadBinary(`/timetables/pdf?classRoomId=${selClass || 1}&sectionId=${selSection}`, `timetable-${selSection}.pdf`)}
                className="px-3 py-1.5 rounded-xl bg-blue-50 text-blue-700 text-xs font-semibold inline-flex items-center gap-1"
              >
                <Download className="w-3.5 h-3.5" /> PDF
              </button>
            )}
          </>
        }
      >
        {isAdmin && (
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/timetables/periods", {
                classRoomId: Number(selClass),
                sectionId: Number(selSection),
                dayOfWeek: ttForm.dayOfWeek,
                periodNumber: Number(ttForm.periodNumber),
                startTime: ttForm.startTime,
                endTime: ttForm.endTime,
                subjectId: ttForm.breakPeriod ? null : Number(ttForm.subjectId),
                teacherId: ttForm.breakPeriod ? null : Number(ttForm.teacherId),
                roomNumber: ttForm.roomNumber,
                breakPeriod: ttForm.breakPeriod,
              }).then(() => {
                notify("success", "Period scheduled");
                loadTimetable();
              }).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-9 gap-2 mb-5 text-xs items-center"
          >
            <select value={ttForm.dayOfWeek} onChange={(e) => setTtForm({ ...ttForm, dayOfWeek: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              {["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"].map((d) => <option key={d} value={d}>{d}</option>)}
            </select>
            <input type="number" min={1} max={10} value={ttForm.periodNumber} onChange={(e) => setTtForm({ ...ttForm, periodNumber: e.target.value })} placeholder="Period" className="px-2.5 py-2 border rounded-xl" />
            <input value={ttForm.startTime} onChange={(e) => setTtForm({ ...ttForm, startTime: e.target.value })} placeholder="Start" className="px-2.5 py-2 border rounded-xl" />
            <input value={ttForm.endTime} onChange={(e) => setTtForm({ ...ttForm, endTime: e.target.value })} placeholder="End" className="px-2.5 py-2 border rounded-xl" />
            <select disabled={ttForm.breakPeriod} value={ttForm.subjectId} onChange={(e) => setTtForm({ ...ttForm, subjectId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white disabled:opacity-40">
              {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
            <select disabled={ttForm.breakPeriod} value={ttForm.teacherId} onChange={(e) => setTtForm({ ...ttForm, teacherId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white disabled:opacity-40">
              {teachers.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}
            </select>
            <input value={ttForm.roomNumber} onChange={(e) => setTtForm({ ...ttForm, roomNumber: e.target.value })} placeholder="Room" className="px-2.5 py-2 border rounded-xl" />
            <label className="flex items-center gap-1.5 text-xs"><input type="checkbox" checked={ttForm.breakPeriod} onChange={(e) => setTtForm({ ...ttForm, breakPeriod: e.target.checked })} /> Break</label>
            <button className="px-3 py-2 rounded-xl bg-blue-600 text-white font-semibold">Add Period</button>
          </form>
        )}

        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Day</th><th className="py-2">Period</th><th className="py-2">Timing</th><th className="py-2">Subject</th><th className="py-2">Teacher</th><th className="py-2">Room</th><th className="py-2 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {periods.map((p) => (
              <tr key={p.id}>
                <td className="py-2.5 font-semibold text-xs">{p.dayOfWeek}</td>
                <td className="py-2.5 text-xs">Period {p.periodNumber}</td>
                <td className="py-2.5 text-xs font-mono">{p.startTime} - {p.endTime}</td>
                <td className="py-2.5 font-medium">{p.breakPeriod ? "BREAK" : subjMap[p.subjectId] || "-"}</td>
                <td className="py-2.5 text-xs">{teacherMap[p.teacherId] || "-"}</td>
                <td className="py-2.5 text-xs">{p.roomNumber || "-"}</td>
                <td className="py-2.5 text-right">
                  {isAdmin && (
                    <button onClick={() => deleteData(`/timetables/periods/${p.id}`).then(loadTimetable)} className="p-1 text-rose-500 hover:bg-rose-50 rounded">
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      {isAdmin && (
        <>
          <div className="grid lg:grid-cols-4 gap-6">
            <Panel title="Academic Years">
              <div className="space-y-2 text-xs">
                {years.map((y) => (
                  <div key={y.id} className="p-2.5 rounded-xl border flex items-center justify-between">
                    <div>
                      <div className="font-bold">{y.name}</div>
                      <StatusBadge status={y.current ? "ACTIVE" : y.status} />
                    </div>
                    {!y.current && (
                      <button onClick={() => patchData(`/academics/years/${y.id}/activate`).then(loadMeta)} className="px-2.5 py-1 rounded-lg bg-blue-50 text-blue-700 font-semibold">
                        Set Current
                      </button>
                    )}
                  </div>
                ))}
              </div>
            </Panel>

            <Panel title="Classes">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/academics/classes", { name: newClass.name, numericLevel: Number(newClass.numericLevel) })
                    .then(() => { notify("success", "Class created"); setNewClass({ name: "", numericLevel: "12" }); loadMeta(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="flex gap-2 mb-3 text-xs"
              >
                <input required placeholder="e.g. Grade 12" value={newClass.name} onChange={(e) => setNewClass({ ...newClass, name: e.target.value })} className="flex-1 px-2.5 py-1.5 border rounded-lg" />
                <input required type="number" value={newClass.numericLevel} onChange={(e) => setNewClass({ ...newClass, numericLevel: e.target.value })} className="w-16 px-2.5 py-1.5 border rounded-lg" />
                <button className="px-3 py-1.5 rounded-lg bg-blue-600 text-white"><Plus className="w-3.5 h-3.5" /></button>
              </form>
              <div className="space-y-1.5 text-xs">
                {classes.map((c) => <div key={c.id} className="p-2 rounded-lg bg-slate-50 font-medium">{c.name} (Level {c.numericLevel})</div>)}
              </div>
            </Panel>

            <Panel title="Sections">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/academics/sections", { classRoomId: Number(newSection.classRoomId), name: newSection.name, roomNumber: newSection.roomNumber, capacity: Number(newSection.capacity) })
                    .then(() => { notify("success", "Section created"); setNewSection({ ...newSection, name: "" }); loadMeta(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="space-y-2 mb-3 text-xs"
              >
                <select value={newSection.classRoomId} onChange={(e) => setNewSection({ ...newSection, classRoomId: e.target.value })} className="w-full px-2.5 py-1.5 border rounded-lg bg-white">
                  {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                <div className="flex gap-2">
                  <input required placeholder="Sec (C)" value={newSection.name} onChange={(e) => setNewSection({ ...newSection, name: e.target.value })} className="flex-1 px-2 py-1.5 border rounded-lg" />
                  <input placeholder="Room" value={newSection.roomNumber} onChange={(e) => setNewSection({ ...newSection, roomNumber: e.target.value })} className="w-20 px-2 py-1.5 border rounded-lg" />
                  <button className="px-3 py-1.5 rounded-lg bg-blue-600 text-white"><Plus className="w-3.5 h-3.5" /></button>
                </div>
              </form>
              <div className="space-y-1 text-xs">
                {sections.map((s) => <div key={s.id} className="p-2 rounded-lg bg-slate-50">{classMap[s.classRoomId] || s.classRoomId} - Sec {s.name} ({s.roomNumber})</div>)}
              </div>
            </Panel>

            <Panel title="Subjects">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/academics/subjects", { code: newSubject.code, name: newSubject.name, maxMarks: Number(newSubject.maxMarks), passingMarks: Number(newSubject.passingMarks) })
                    .then(() => { notify("success", "Subject added"); setNewSubject({ code: "", name: "", maxMarks: "100", passingMarks: "35" }); loadMeta(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="flex gap-2 mb-3 text-xs"
              >
                <input required placeholder="Code" value={newSubject.code} onChange={(e) => setNewSubject({ ...newSubject, code: e.target.value })} className="w-20 px-2 py-1.5 border rounded-lg" />
                <input required placeholder="Subject Name" value={newSubject.name} onChange={(e) => setNewSubject({ ...newSubject, name: e.target.value })} className="flex-1 px-2 py-1.5 border rounded-lg" />
                <button className="px-3 py-1.5 rounded-lg bg-blue-600 text-white"><Plus className="w-3.5 h-3.5" /></button>
              </form>
              <div className="space-y-1.5 text-xs">
                {subjects.map((s) => <div key={s.id} className="p-2 rounded-lg bg-slate-50 flex justify-between"><span className="font-medium">{s.name}</span><span className="font-mono text-slate-500">{s.code}</span></div>)}
              </div>
            </Panel>
          </div>

          <Panel title="Teacher Subject Assignments" subtitle="Prevents duplicate teacher-section-subject allocations">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/teachers/assignments", {
                  teacherId: Number(assignForm.teacherId),
                  classRoomId: Number(assignForm.classRoomId),
                  sectionId: Number(assignForm.sectionId),
                  subjectId: Number(assignForm.subjectId),
                }).then(() => { notify("success", "Teacher assigned"); loadMeta(); }).catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-5 gap-2 mb-4 text-xs"
            >
              <select value={assignForm.teacherId} onChange={(e) => setAssignForm({ ...assignForm, teacherId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {teachers.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}
              </select>
              <select value={assignForm.classRoomId} onChange={(e) => setAssignForm({ ...assignForm, classRoomId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <select value={assignForm.sectionId} onChange={(e) => setAssignForm({ ...assignForm, sectionId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {sections.map((s) => <option key={s.id} value={s.id}>{classMap[s.classRoomId] || ""} - Sec {s.name}</option>)}
              </select>
              <select value={assignForm.subjectId} onChange={(e) => setAssignForm({ ...assignForm, subjectId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select>
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Assign Teacher</button>
            </form>
            <div className="grid sm:grid-cols-3 gap-2 text-xs">
              {assignments.map((a) => (
                <div key={a.id} className="p-2.5 rounded-xl border">
                  <b>{teacherMap[a.teacherId] || a.teacherId}</b> → {classMap[a.classRoomId]} Sec {sectionMap[a.sectionId]} ({subjMap[a.subjectId]})
                </div>
              ))}
            </div>
          </Panel>
        </>
      )}
    </div>
  );
}
