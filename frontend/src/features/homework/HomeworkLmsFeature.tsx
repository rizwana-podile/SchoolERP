import React, { useEffect, useState } from "react";
import { BookOpen, Plus, Upload } from "lucide-react";
import { getData, patchData, postData, postMultipart } from "../../services/api";
import { EmptyState, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function HomeworkLmsFeature() {
  const { user, notify } = useAuth();
  const [homework, setHomework] = useState<{ id: number; title: string; instructions: string; dueDate: string }[]>([]);
  const [assignments, setAssignments] = useState<{ id: number; title: string; description: string; dueDate: string; maxMarks: number }[]>([]);
  const [materials, setMaterials] = useState<{ id: number; chapterName: string; title: string; materialType: string; externalUrl?: string; filePath?: string; description?: string }[]>([]);
  const [classes, setClasses] = useState<{ id: number; name: string }[]>([]);
  const [sections, setSections] = useState<{ id: number; name: string }[]>([]);
  const [subjects, setSubjects] = useState<{ id: number; name: string }[]>([]);
  const [hwForm, setHwForm] = useState({ classRoomId: "2", sectionId: "2", subjectId: "1", title: "", instructions: "", dueDate: new Date().toISOString().slice(0, 10) });
  const [asgForm, setAsgForm] = useState({ classRoomId: "2", sectionId: "2", subjectId: "1", title: "", description: "", dueDate: new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10), maxMarks: "20" });
  const [matForm, setMatForm] = useState({ classRoomId: "2", subjectId: "1", chapterName: "", title: "", materialType: "NOTES", externalUrl: "", description: "" });
  const [matFile, setMatFile] = useState<File | null>(null);
  const [subText, setSubText] = useState<Record<number, string>>({});
  const [gradeInputs, setGradeInputs] = useState<Record<number, { marks: string; feedback: string }>>({});
  const [submissions, setSubmissions] = useState<Record<number, { id: number; studentId: number; submissionText: string; lateSubmission: boolean; marksAwarded?: number; feedback?: string; status: string }[]>>({});

  const isTeacher = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER"].includes(user?.role || "");

  const load = () => {
    getData<typeof homework>("/homework").then(setHomework).catch(() => {});
    getData<typeof assignments>("/assignments").then((asg) => {
      setAssignments(asg);
      asg.forEach((a) => {
        getData<typeof submissions[0]>(`/assignments/${a.id}/submissions`)
          .then((list) => setSubmissions((prev) => ({ ...prev, [a.id]: list })))
          .catch(() => {});
      });
    }).catch(() => {});
    getData<typeof materials>("/lms/materials").then(setMaterials).catch(() => {});
    getData<typeof classes>("/academics/classes").then(setClasses).catch(() => {});
    getData<typeof sections>("/academics/sections").then(setSections).catch(() => {});
    getData<typeof subjects>("/academics/subjects").then(setSubjects).catch(() => {});
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      {isTeacher && (
        <div className="grid lg:grid-cols-2 gap-6">
          <Panel title="Assign Homework">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/homework", { ...hwForm, classRoomId: Number(hwForm.classRoomId), sectionId: Number(hwForm.sectionId), subjectId: Number(hwForm.subjectId) })
                  .then(() => { notify("success", "Homework assigned & students notified"); setHwForm({ ...hwForm, title: "", instructions: "" }); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="space-y-3 text-xs"
            >
              <div className="grid grid-cols-3 gap-2">
                <select value={hwForm.classRoomId} onChange={(e) => setHwForm({ ...hwForm, classRoomId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                <select value={hwForm.sectionId} onChange={(e) => setHwForm({ ...hwForm, sectionId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {sections.map((s) => <option key={s.id} value={s.id}>Sec {s.name}</option>)}
                </select>
                <select value={hwForm.subjectId} onChange={(e) => setHwForm({ ...hwForm, subjectId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {subjects.map((sub) => <option key={sub.id} value={sub.id}>{sub.name}</option>)}
                </select>
              </div>
              <input required placeholder="Homework Title" value={hwForm.title} onChange={(e) => setHwForm({ ...hwForm, title: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
              <textarea required placeholder="Instructions" value={hwForm.instructions} onChange={(e) => setHwForm({ ...hwForm, instructions: e.target.value })} className="w-full px-3 py-2 border rounded-xl" rows={2} />
              <div className="flex gap-2">
                <input type="date" value={hwForm.dueDate} onChange={(e) => setHwForm({ ...hwForm, dueDate: e.target.value })} className="px-3 py-2 border rounded-xl" />
                <button className="flex-1 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-4 h-4" /> Publish Homework</button>
              </div>
            </form>
          </Panel>

          <Panel title="Upload LMS Study Material">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const fd = new FormData();
                fd.append("classRoomId", matForm.classRoomId);
                fd.append("subjectId", matForm.subjectId);
                fd.append("chapterName", matForm.chapterName);
                fd.append("title", matForm.title);
                fd.append("materialType", matForm.materialType);
                if (matForm.externalUrl) fd.append("externalUrl", matForm.externalUrl);
                if (matForm.description) fd.append("description", matForm.description);
                if (matFile) fd.append("file", matFile);
                postMultipart("/lms/materials", fd)
                  .then(() => { notify("success", "Study material published"); setMatForm({ ...matForm, chapterName: "", title: "", externalUrl: "", description: "" }); setMatFile(null); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="space-y-3 text-xs"
            >
              <div className="grid grid-cols-3 gap-2">
                <select value={matForm.classRoomId} onChange={(e) => setMatForm({ ...matForm, classRoomId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                <select value={matForm.subjectId} onChange={(e) => setMatForm({ ...matForm, subjectId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {subjects.map((sub) => <option key={sub.id} value={sub.id}>{sub.name}</option>)}
                </select>
                <select value={matForm.materialType} onChange={(e) => setMatForm({ ...matForm, materialType: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  <option value="NOTES">Notes</option><option value="WORKSHEET">Worksheet</option><option value="VIDEO_LINK">Video Link</option>
                </select>
              </div>
              <input required placeholder="Chapter Name" value={matForm.chapterName} onChange={(e) => setMatForm({ ...matForm, chapterName: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
              <input required placeholder="Resource Title" value={matForm.title} onChange={(e) => setMatForm({ ...matForm, title: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
              <input placeholder="External Link (optional)" value={matForm.externalUrl} onChange={(e) => setMatForm({ ...matForm, externalUrl: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
              <label className="block text-[11px] text-slate-600">
                Attach PDF/Worksheet (optional):
                <input type="file" onChange={(e) => setMatFile(e.target.files?.[0] || null)} className="mt-1 block w-full text-xs" />
              </label>
              <button className="w-full py-2 rounded-xl bg-blue-600 text-white font-semibold">Publish LMS Resource</button>
            </form>
          </Panel>

          <div className="lg:col-span-2">
          <Panel title="Create Graded Assignment">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/assignments", {
                  title: asgForm.title,
                  description: asgForm.description,
                  classRoomId: Number(asgForm.classRoomId),
                  sectionId: Number(asgForm.sectionId),
                  subjectId: Number(asgForm.subjectId),
                  dueDate: `${asgForm.dueDate}T23:59:00Z`,
                  maxMarks: Number(asgForm.maxMarks),
                })
                  .then(() => { notify("success", "Graded assignment created"); setAsgForm({ ...asgForm, title: "", description: "" }); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-6 gap-2 text-xs"
            >
              <select value={asgForm.classRoomId} onChange={(e) => setAsgForm({ ...asgForm, classRoomId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <select value={asgForm.sectionId} onChange={(e) => setAsgForm({ ...asgForm, sectionId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {sections.map((s) => <option key={s.id} value={s.id}>Sec {s.name}</option>)}
              </select>
              <select value={asgForm.subjectId} onChange={(e) => setAsgForm({ ...asgForm, subjectId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {subjects.map((sub) => <option key={sub.id} value={sub.id}>{sub.name}</option>)}
              </select>
              <input required placeholder="Assignment Title" value={asgForm.title} onChange={(e) => setAsgForm({ ...asgForm, title: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl" />
              <input type="number" min={1} max={100} value={asgForm.maxMarks} onChange={(e) => setAsgForm({ ...asgForm, maxMarks: e.target.value })} placeholder="Max Marks" className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="Instructions / Rubric" value={asgForm.description} onChange={(e) => setAsgForm({ ...asgForm, description: e.target.value })} className="sm:col-span-4 px-2.5 py-2 border rounded-xl" />
              <input type="date" value={asgForm.dueDate} onChange={(e) => setAsgForm({ ...asgForm, dueDate: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Create Assignment</button>
            </form>
          </Panel>
          </div>
        </div>
      )}

      <div className="grid lg:grid-cols-2 gap-6">
        <Panel title="Homework Feed">
          <div className="space-y-3">
            {homework.map((h) => (
              <div key={h.id} className="p-3.5 rounded-xl border bg-slate-50/70">
                <div className="flex justify-between items-start"><span className="font-bold text-sm">{h.title}</span><span className="text-xs font-mono text-blue-600">Due {h.dueDate}</span></div>
                <p className="text-xs text-slate-600 mt-1">{h.instructions}</p>
              </div>
            ))}
            {homework.length === 0 && <EmptyState message="No homework assigned." />}
          </div>
        </Panel>

        <Panel title="LMS Study Materials">
          <div className="space-y-3">
            {materials.map((m) => (
              <div key={m.id} className="p-3.5 rounded-xl border flex justify-between items-center gap-3">
                <div>
                  <div className="text-[11px] uppercase font-bold text-blue-600">{m.chapterName} • {m.materialType}</div>
                  <div className="font-semibold text-sm flex items-center gap-1.5"><BookOpen className="w-4 h-4 text-blue-500" /> {m.title}</div>
                  {m.description && <div className="text-xs text-slate-500 mt-0.5">{m.description}</div>}
                </div>
                {m.externalUrl && (
                  <a href={m.externalUrl} target="_blank" rel="noreferrer" className="px-3 py-1.5 rounded-lg bg-blue-50 text-blue-700 text-xs font-semibold shrink-0">Open Link</a>
                )}
              </div>
            ))}
            {materials.length === 0 && <EmptyState message="No study materials yet." />}
          </div>
        </Panel>
      </div>

      <Panel title="Graded Assignments & Submissions">
        <div className="space-y-4">
          {assignments.map((a) => (
            <div key={a.id} className="p-4 rounded-xl border space-y-3">
              <div className="flex justify-between items-center">
                <div>
                  <div className="font-bold text-sm">{a.title} (Max {a.maxMarks} marks)</div>
                  <div className="text-xs text-slate-600">{a.description}</div>
                </div>
                <span className="text-xs font-mono text-slate-500">Due {new Date(a.dueDate).toLocaleDateString()}</span>
              </div>
              {user?.role === "STUDENT" && (
                <div className="flex flex-wrap gap-2 items-center">
                  <input placeholder="Write submission summary..." value={subText[a.id] || ""} onChange={(e) => setSubText({ ...subText, [a.id]: e.target.value })} className="flex-1 px-3 py-1.5 border rounded-xl text-xs" />
                  <label className="px-3 py-1.5 rounded-xl bg-blue-600 text-white text-xs font-semibold cursor-pointer inline-flex items-center gap-1">
                    <Upload className="w-3.5 h-3.5" /> Submit File / Text
                    <input
                      type="file"
                      className="hidden"
                      onChange={(e) => {
                        const fd = new FormData();
                        if (subText[a.id]) fd.append("submissionText", subText[a.id]);
                        if (e.target.files?.[0]) fd.append("file", e.target.files[0]);
                        postMultipart(`/assignments/${a.id}/submit`, fd).then(() => { notify("success", "Assignment submitted"); load(); }).catch((er) => notify("error", er.message));
                      }}
                    />
                  </label>
                  <button
                    onClick={() => {
                      const fd = new FormData();
                      fd.append("submissionText", subText[a.id] || "Completed online");
                      postMultipart(`/assignments/${a.id}/submit`, fd).then(() => { notify("success", "Assignment submitted"); load(); }).catch((er) => notify("error", er.message));
                    }}
                    className="px-3 py-1.5 rounded-xl border text-xs font-semibold"
                  >
                    Submit Text
                  </button>
                </div>
              )}
              {(submissions[a.id] || []).map((sub) => (
                <div key={sub.id} className="p-2.5 rounded-lg bg-slate-50 text-xs flex flex-wrap items-center justify-between gap-2">
                  <div>
                    Student #{sub.studentId}: {sub.submissionText || "File uploaded"} {sub.lateSubmission && <span className="text-rose-600 font-bold">(LATE)</span>}
                  </div>
                  <div className="flex items-center gap-2">
                    <StatusBadge status={sub.status} />
                    {sub.marksAwarded != null && <span className="font-bold">Score: {sub.marksAwarded}/{a.maxMarks}</span>}
                    {isTeacher && sub.status !== "GRADED" && (
                      <div className="flex items-center gap-1.5">
                        <input
                          type="number"
                          min={0}
                          max={a.maxMarks}
                          placeholder={String(a.maxMarks)}
                          value={gradeInputs[sub.id]?.marks ?? ""}
                          onChange={(e) => setGradeInputs({ ...gradeInputs, [sub.id]: { marks: e.target.value, feedback: gradeInputs[sub.id]?.feedback || "" } })}
                          className="w-16 px-2 py-1 border rounded-lg text-xs"
                        />
                        <input
                          placeholder="Feedback"
                          value={gradeInputs[sub.id]?.feedback ?? ""}
                          onChange={(e) => setGradeInputs({ ...gradeInputs, [sub.id]: { marks: gradeInputs[sub.id]?.marks || String(a.maxMarks), feedback: e.target.value } })}
                          className="w-28 px-2 py-1 border rounded-lg text-xs"
                        />
                        <button
                          onClick={() => {
                            const g = gradeInputs[sub.id];
                            const score = g?.marks ? Number(g.marks) : a.maxMarks;
                            patchData(`/assignments/submissions/${sub.id}/grade`, { marksAwarded: score, feedback: g?.feedback || "Reviewed" })
                              .then(() => { notify("success", "Submission graded"); load(); })
                              .catch((er) => notify("error", er.message));
                          }}
                          className="px-2 py-1 rounded bg-emerald-600 text-white"
                        >
                          Grade
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              ))}
            </div>
          ))}
        </div>
      </Panel>
    </div>
  );
}
