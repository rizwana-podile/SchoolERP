import React, { useEffect, useState } from "react";
import { Calendar, FileText, Plus, Upload, UserCheck } from "lucide-react";
import { getData, patchData, postData, postMultipart } from "../../services/api";
import { EmptyState, Modal, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

interface Admission {
  id: number;
  applicationNumber: string;
  applicantName: string;
  dateOfBirth: string;
  gender: string;
  parentName: string;
  parentPhone: string;
  parentEmail: string;
  previousSchool?: string;
  interviewDate?: string;
  interviewNotes?: string;
  status: string;
  admissionFeePaid: boolean;
}

interface AdmissionDoc {
  id: number;
  documentType: string;
  fileName: string;
  verified: boolean;
  uploadedAt: string;
}

interface Visitor {
  id: number;
  visitorName: string;
  phone: string;
  purpose: string;
  whomToMeet?: string;
  checkInAt: string;
  checkOutAt?: string;
  status: string;
}

export function AdmissionsFeature() {
  const { notify } = useAuth();
  const [list, setList] = useState<Admission[]>([]);
  const [classes, setClasses] = useState<{ id: number; name: string }[]>([]);
  const [sections, setSections] = useState<{ id: number; classRoomId: number; name: string }[]>([]);
  const [createOpen, setCreateOpen] = useState(false);
  const [enrollTarget, setEnrollTarget] = useState<Admission | null>(null);
  const [interviewTarget, setInterviewTarget] = useState<Admission | null>(null);
  const [docsTarget, setDocsTarget] = useState<Admission | null>(null);
  const [docs, setDocs] = useState<AdmissionDoc[]>([]);
  const [interviewForm, setInterviewForm] = useState({ interviewDate: "", interviewNotes: "" });
  const [enrollForm, setEnrollForm] = useState({ classRoomId: "", sectionId: "", rollNumber: "15" });
  const [form, setForm] = useState({
    applicantName: "", dateOfBirth: "2012-04-12", gender: "FEMALE",
    parentName: "", parentPhone: "", parentEmail: "", previousSchool: "", previousGrade: "Grade 8",
  });

  const load = () => {
    getData<Admission[]>("/admissions").then(setList).catch((e) => notify("error", e.message));
    getData<typeof classes>("/academics/classes").then((c) => {
      setClasses(c);
      if (c.length) setEnrollForm((f) => ({ ...f, classRoomId: String(c[0].id) }));
    }).catch(() => {});
    getData<typeof sections>("/academics/sections").then((s) => {
      setSections(s);
      if (s.length) setEnrollForm((f) => ({ ...f, sectionId: String(s[0].id) }));
    }).catch(() => {});
  };

  useEffect(() => { load(); }, []);

  const openDocs = (a: Admission) => {
    setDocsTarget(a);
    getData<AdmissionDoc[]>(`/admissions/${a.id}/documents`).then(setDocs).catch(() => setDocs([]));
  };

  const submitAdmission = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await postData("/admissions", form);
      notify("success", "Admission enquiry recorded");
      setCreateOpen(false);
      setForm({ applicantName: "", dateOfBirth: "2012-04-12", gender: "FEMALE", parentName: "", parentPhone: "", parentEmail: "", previousSchool: "", previousGrade: "Grade 8" });
      load();
    } catch (err) {
      notify("error", err instanceof Error ? err.message : "Failed");
    }
  };

  const approveAndEnroll = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!enrollTarget) return;
    try {
      await postData(`/admissions/${enrollTarget.id}/approve-enroll`, {
        classRoomId: Number(enrollForm.classRoomId),
        sectionId: Number(enrollForm.sectionId),
        rollNumber: Number(enrollForm.rollNumber),
        createAccounts: true,
      });
      notify("success", "Admission approved & student enrolled with temporary credentials!");
      setEnrollTarget(null);
      load();
    } catch (err) {
      notify("error", err instanceof Error ? err.message : "Enrollment failed");
    }
  };

  return (
    <div className="space-y-6">
      <Panel
        title="Admissions & Enrollment Pipeline"
        subtitle="Enquiry → Document Verification → Interview → Approval & Student Enrollment"
        actions={
          <button onClick={() => setCreateOpen(true)} className="px-3.5 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold inline-flex items-center gap-1.5">
            <Plus className="w-4 h-4" /> New Enquiry
          </button>
        }
      >
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-500 border-b">
                <th className="py-2.5 pr-3">App #</th>
                <th className="py-2.5 pr-3">Applicant</th>
                <th className="py-2.5 pr-3">Parent Contact</th>
                <th className="py-2.5 pr-3">Interview</th>
                <th className="py-2.5 pr-3">Status</th>
                <th className="py-2.5 text-right">Workflow Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {list.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50/60">
                  <td className="py-3 pr-3 font-mono text-xs font-semibold">{a.applicationNumber}</td>
                  <td className="py-3 pr-3">
                    <div className="font-semibold">{a.applicantName}</div>
                    <div className="text-xs text-slate-500">{a.gender} • DOB {a.dateOfBirth} • {a.previousSchool || "N/A"}</div>
                  </td>
                  <td className="py-3 pr-3 text-xs">
                    <div className="font-medium">{a.parentName}</div>
                    <div className="text-slate-500">{a.parentEmail} • {a.parentPhone}</div>
                  </td>
                  <td className="py-3 pr-3 text-xs">
                    {a.interviewDate ? new Date(a.interviewDate).toLocaleString() : "Not scheduled"}
                  </td>
                  <td className="py-3 pr-3"><StatusBadge status={a.status} /></td>
                  <td className="py-3 text-right space-x-1.5 whitespace-nowrap">
                    <button onClick={() => openDocs(a)} className="px-2 py-1 rounded-lg border text-xs inline-flex items-center gap-1">
                      <FileText className="w-3.5 h-3.5" /> Docs
                    </button>
                    {a.status !== "ENROLLED" && a.status !== "REJECTED" && (
                      <>
                        <label className="inline-flex items-center gap-1 px-2 py-1 rounded-lg border text-xs cursor-pointer hover:bg-slate-50">
                          <Upload className="w-3.5 h-3.5" /> Upload
                          <input
                            type="file"
                            className="hidden"
                            onChange={(e) => {
                              const file = e.target.files?.[0];
                              if (!file) return;
                              const fd = new FormData();
                              fd.append("documentType", "BIRTH_CERTIFICATE");
                              fd.append("file", file);
                              postMultipart(`/admissions/${a.id}/documents`, fd)
                                .then(() => notify("success", "Document uploaded"))
                                .catch((er) => notify("error", er.message));
                            }}
                          />
                        </label>
                        <button
                          onClick={() => {
                            setInterviewTarget(a);
                            setInterviewForm({ interviewDate: new Date(Date.now() + 86400000).toISOString().slice(0, 16), interviewNotes: a.interviewNotes || "" });
                          }}
                          className="px-2 py-1 rounded-lg border text-xs inline-flex items-center gap-1 text-indigo-700"
                        >
                          <Calendar className="w-3.5 h-3.5" /> Interview
                        </button>
                        <button
                          onClick={() => patchData(`/admissions/${a.id}/verify`, { status: "DOCS_VERIFIED" }).then(load).catch((er) => notify("error", er.message))}
                          className="px-2 py-1 rounded-lg border text-xs hover:bg-blue-50 text-blue-700"
                        >
                          Verify
                        </button>
                        <button
                          onClick={() => setEnrollTarget(a)}
                          className="px-2.5 py-1 rounded-lg bg-emerald-600 text-white text-xs font-medium"
                        >
                          Enroll
                        </button>
                        <button
                          onClick={() => patchData(`/admissions/${a.id}/reject`, { remarks: "Incomplete criteria" }).then(load).catch((er) => notify("error", er.message))}
                          className="px-2 py-1 rounded-lg border border-rose-200 text-rose-600 text-xs"
                        >
                          Reject
                        </button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {list.length === 0 && <EmptyState message="No admission applications yet." />}
        </div>
      </Panel>

      <Modal open={createOpen} title="Register Admission Application" onClose={() => setCreateOpen(false)}>
        <form onSubmit={submitAdmission} className="space-y-3 text-sm">
          <div className="grid sm:grid-cols-2 gap-3">
            <input required placeholder="Applicant Full Name" value={form.applicantName} onChange={(e) => setForm({ ...form, applicantName: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input required type="date" value={form.dateOfBirth} onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              <option value="FEMALE">Female</option><option value="MALE">Male</option><option value="OTHER">Other</option>
            </select>
            <input placeholder="Previous Grade" value={form.previousGrade} onChange={(e) => setForm({ ...form, previousGrade: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input required placeholder="Parent Name" value={form.parentName} onChange={(e) => setForm({ ...form, parentName: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input required type="email" placeholder="Parent Email" value={form.parentEmail} onChange={(e) => setForm({ ...form, parentEmail: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input required placeholder="Parent Phone" value={form.parentPhone} onChange={(e) => setForm({ ...form, parentPhone: e.target.value })} className="px-3 py-2 border rounded-xl" />
            <input placeholder="Previous School" value={form.previousSchool} onChange={(e) => setForm({ ...form, previousSchool: e.target.value })} className="px-3 py-2 border rounded-xl" />
          </div>
          <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white font-semibold">Save Application</button>
        </form>
      </Modal>

      <Modal open={!!interviewTarget} title={`Schedule Interview: ${interviewTarget?.applicantName || ""}`} onClose={() => setInterviewTarget(null)}>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!interviewTarget) return;
            patchData(`/admissions/${interviewTarget.id}/verify`, {
              status: "INTERVIEW_SCHEDULED",
              interviewDate: new Date(interviewForm.interviewDate).toISOString(),
              interviewNotes: interviewForm.interviewNotes,
            }).then(() => {
              notify("success", "Interview scheduled");
              setInterviewTarget(null);
              load();
            }).catch((er) => notify("error", er.message));
          }}
          className="space-y-3 text-sm"
        >
          <input required type="datetime-local" value={interviewForm.interviewDate} onChange={(e) => setInterviewForm({ ...interviewForm, interviewDate: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
          <textarea placeholder="Interview panel notes / venue" value={interviewForm.interviewNotes} onChange={(e) => setInterviewForm({ ...interviewForm, interviewNotes: e.target.value })} className="w-full px-3 py-2 border rounded-xl" rows={3} />
          <button className="w-full py-2.5 rounded-xl bg-indigo-600 text-white font-semibold">Confirm Interview Slot</button>
        </form>
      </Modal>

      <Modal open={!!docsTarget} title={`Documents: ${docsTarget?.applicantName || ""}`} onClose={() => setDocsTarget(null)}>
        <div className="space-y-2 text-xs">
          {docs.map((d) => (
            <div key={d.id} className="p-2.5 rounded-xl border flex justify-between items-center">
              <div><b>{d.documentType}</b> — {d.fileName}</div>
              <StatusBadge status={d.verified ? "VERIFIED" : "PENDING"} />
            </div>
          ))}
          {docs.length === 0 && <EmptyState message="No documents uploaded for this applicant." />}
        </div>
      </Modal>

      <Modal open={!!enrollTarget} title={`Approve & Enroll: ${enrollTarget?.applicantName || ""}`} onClose={() => setEnrollTarget(null)}>
        <form onSubmit={approveAndEnroll} className="space-y-3 text-sm">
          <div className="grid sm:grid-cols-3 gap-3">
            <div>
              <label className="text-xs font-semibold">Class</label>
              <select value={enrollForm.classRoomId} onChange={(e) => setEnrollForm({ ...enrollForm, classRoomId: e.target.value })} className="mt-1 w-full px-3 py-2 border rounded-xl bg-white">
                {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div>
              <label className="text-xs font-semibold">Section</label>
              <select value={enrollForm.sectionId} onChange={(e) => setEnrollForm({ ...enrollForm, sectionId: e.target.value })} className="mt-1 w-full px-3 py-2 border rounded-xl bg-white">
                {sections.filter((s) => !enrollForm.classRoomId || s.classRoomId === Number(enrollForm.classRoomId)).map((s) => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="text-xs font-semibold">Roll Number</label>
              <input type="number" value={enrollForm.rollNumber} onChange={(e) => setEnrollForm({ ...enrollForm, rollNumber: e.target.value })} className="mt-1 w-full px-3 py-2 border rounded-xl" />
            </div>
          </div>
          <p className="text-xs text-slate-500">Creates student record, academic enrollment, and linked parent account automatically.</p>
          <button className="w-full py-2.5 rounded-xl bg-emerald-600 text-white font-semibold">Confirm Enrollment</button>
        </form>
      </Modal>
    </div>
  );
}

export function VisitorsFeature() {
  const { notify } = useAuth();
  const [list, setList] = useState<Visitor[]>([]);
  const [form, setForm] = useState({ visitorName: "", phone: "", purpose: "", whomToMeet: "" });

  const load = () => getData<Visitor[]>("/visitors").then(setList).catch((e) => notify("error", e.message));
  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      <Panel title="Check-In Visitor" subtitle="Campus gate & reception visitor register">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/visitors", form).then(() => {
              notify("success", "Visitor checked in");
              setForm({ visitorName: "", phone: "", purpose: "", whomToMeet: "" });
              load();
            }).catch((er) => notify("error", er.message));
          }}
          className="grid sm:grid-cols-5 gap-3 text-sm"
        >
          <input required placeholder="Visitor Name" value={form.visitorName} onChange={(e) => setForm({ ...form, visitorName: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input required placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input required placeholder="Purpose" value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input placeholder="Whom to Meet" value={form.whomToMeet} onChange={(e) => setForm({ ...form, whomToMeet: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <button className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1.5">
            <UserCheck className="w-4 h-4" /> Check In
          </button>
        </form>
      </Panel>

      <Panel title="Visitor Log">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Name</th><th className="py-2">Phone</th><th className="py-2">Purpose</th><th className="py-2">Meet</th><th className="py-2">Status</th><th className="py-2 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {list.map((v) => (
              <tr key={v.id}>
                <td className="py-2.5 font-medium">{v.visitorName}</td>
                <td className="py-2.5 text-xs">{v.phone}</td>
                <td className="py-2.5 text-xs">{v.purpose}</td>
                <td className="py-2.5 text-xs">{v.whomToMeet || "-"}</td>
                <td className="py-2.5"><StatusBadge status={v.status} /></td>
                <td className="py-2.5 text-right">
                  {v.status === "CHECKED_IN" && (
                    <button onClick={() => patchData(`/visitors/${v.id}/checkout`).then(load)} className="px-2.5 py-1 rounded-lg border text-xs">
                      Check Out
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>
    </div>
  );
}
