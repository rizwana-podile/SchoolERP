import React, { useEffect, useState } from "react";
import { Download, Plus } from "lucide-react";
import { downloadBinary, getData, patchData, postData } from "../../services/api";
import { EmptyState, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

export function ExaminationsFeature() {
  const { user, notify } = useAuth();
  const [exams, setExams] = useState<{ id: number; name: string; category: string; startDate: string; endDate: string; verified: boolean; published: boolean; status: string }[]>([]);
  const [reportCards, setReportCards] = useState<{ id: number; examinationId: number; studentId: number; totalMarks: number; obtainedMarks: number; percentage: number; overallGrade: string; resultStatus: string; classRank?: number }[]>([]);
  const [students, setStudents] = useState<{ id: number; fullName: string }[]>([]);
  const [subjects, setSubjects] = useState<{ id: number; name: string }[]>([]);
  const [examForm, setExamForm] = useState({ name: "", category: "UNIT_TEST", startDate: new Date().toISOString().slice(0, 10), endDate: new Date().toISOString().slice(0, 10) });
  const [marksForm, setMarksForm] = useState({ examinationId: "1", studentId: "1", subjectId: "1", obtainedMarks: "85" });

  const isAdmin = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL"].includes(user?.role || "");
  const canEnterMarks = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER"].includes(user?.role || "");

  const load = () => {
    getData<typeof exams>("/exams").then((ex) => {
      setExams(ex);
      if (ex.length) {
        getData<typeof reportCards>(`/exams/report-cards?examId=${ex[0].id}`).then(setReportCards).catch(() => {});
      }
    }).catch(() => {});
    if (canEnterMarks) {
      getData<PagedResponse<{ id: number; fullName: string }>>("/students?size=100").then((r) => setStudents(r.content)).catch(() => {});
      getData<typeof subjects>("/academics/subjects").then(setSubjects).catch(() => {});
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      {isAdmin && (
        <Panel title="Create Examination" subtitle="Unit Tests, Midterm, Quarterly, Half-Yearly, Annual">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/exams", examForm).then(() => {
                notify("success", "Examination created");
                setExamForm({ ...examForm, name: "" });
                load();
              }).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-5 gap-3 text-sm"
          >
            <input required placeholder="Examination Name" value={examForm.name} onChange={(e) => setExamForm({ ...examForm, name: e.target.value })} className="sm:col-span-2 px-3 py-2 border rounded-xl" />
            <select value={examForm.category} onChange={(e) => setExamForm({ ...examForm, category: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {["UNIT_TEST", "MIDTERM", "QUARTERLY", "HALF_YEARLY", "ANNUAL"].map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
            <input type="date" value={examForm.startDate} onChange={(e) => setExamForm({ ...examForm, startDate: e.target.value, endDate: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <button className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1">
              <Plus className="w-4 h-4" /> Create
            </button>
          </form>
        </Panel>
      )}

      {canEnterMarks && (
        <Panel title="Marks Entry" subtitle="Auto-calculates grade & pass/fail; locked for teachers once published">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/exams/marks", {
                examinationId: Number(marksForm.examinationId),
                entries: [{ studentId: Number(marksForm.studentId), subjectId: Number(marksForm.subjectId), obtainedMarks: Number(marksForm.obtainedMarks) }],
              }).then(() => { notify("success", "Marks saved"); load(); }).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-5 gap-3 text-sm"
          >
            <select value={marksForm.examinationId} onChange={(e) => setMarksForm({ ...marksForm, examinationId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {exams.map((ex) => <option key={ex.id} value={ex.id}>{ex.name}</option>)}
            </select>
            <select value={marksForm.studentId} onChange={(e) => setMarksForm({ ...marksForm, studentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
            </select>
            <select value={marksForm.subjectId} onChange={(e) => setMarksForm({ ...marksForm, subjectId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {subjects.map((sub) => <option key={sub.id} value={sub.id}>{sub.name}</option>)}
            </select>
            <input type="number" step="0.5" min={0} max={100} value={marksForm.obtainedMarks} onChange={(e) => setMarksForm({ ...marksForm, obtainedMarks: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <button className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Save Marks</button>
          </form>
        </Panel>
      )}

      <Panel title="Examinations & Publication Workflow">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Exam Name</th><th className="py-2">Category</th><th className="py-2">Dates</th><th className="py-2">Status</th><th className="py-2 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {exams.map((e) => (
              <tr key={e.id}>
                <td className="py-2.5 font-semibold">{e.name}</td>
                <td className="py-2.5 text-xs">{e.category}</td>
                <td className="py-2.5 text-xs font-mono">{e.startDate} → {e.endDate}</td>
                <td className="py-2.5"><StatusBadge status={e.status} /></td>
                <td className="py-2.5 text-right space-x-1.5">
                  {isAdmin && !e.verified && (
                    <button onClick={() => patchData(`/exams/${e.id}/verify`).then(load)} className="px-2.5 py-1 rounded-lg border text-xs text-blue-700">Verify</button>
                  )}
                  {isAdmin && !e.published && (
                    <button onClick={() => patchData(`/exams/${e.id}/publish`).then(load)} className="px-2.5 py-1 rounded-lg bg-emerald-600 text-white text-xs font-medium">Publish Results</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      <Panel title="Published Report Cards" subtitle="Download official OpenPDF Report Cards">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Exam #</th><th className="py-2">Student #</th><th className="py-2">Marks</th><th className="py-2">Percentage</th><th className="py-2">Grade</th><th className="py-2">Rank</th><th className="py-2">Result</th><th className="py-2 text-right">PDF</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {reportCards.map((rc) => (
              <tr key={rc.id}>
                <td className="py-2.5 text-xs">#{rc.examinationId}</td>
                <td className="py-2.5 text-xs">#{rc.studentId}</td>
                <td className="py-2.5 text-xs">{rc.obtainedMarks} / {rc.totalMarks}</td>
                <td className="py-2.5 font-semibold">{rc.percentage}%</td>
                <td className="py-2.5 font-bold text-blue-700">{rc.overallGrade}</td>
                <td className="py-2.5 text-xs">{rc.classRank ? `#${rc.classRank}` : "-"}</td>
                <td className="py-2.5"><StatusBadge status={rc.resultStatus} /></td>
                <td className="py-2.5 text-right">
                  <button
                    onClick={() => downloadBinary(`/exams/${rc.examinationId}/report-card/${rc.studentId}/pdf`, `report-card-${rc.studentId}.pdf`)}
                    className="px-2.5 py-1 rounded-lg border text-xs inline-flex items-center gap-1 text-blue-700 hover:bg-blue-50"
                  >
                    <Download className="w-3.5 h-3.5" /> Report Card
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {reportCards.length === 0 && <EmptyState message="No published report cards available yet." />}
      </Panel>
    </div>
  );
}
