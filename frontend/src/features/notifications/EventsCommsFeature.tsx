import React, { useEffect, useState } from "react";
import { Award, Calendar, Download, MessageSquare, Plus } from "lucide-react";
import { downloadBinary, getData, patchData, postData } from "../../services/api";
import { EmptyState, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

export function EventsCommsFeature({ mode }: { mode: "events" | "communications" | "certificates" }) {
  const { user, notify } = useAuth();
  const [events, setEvents] = useState<{ id: number; title: string; eventType: string; eventDate: string; targetRoles: string; description: string }[]>([]);
  const [comms, setComms] = useState<{ id: number; category: string; subject: string; message: string; replyText?: string; status: string; createdAt: string }[]>([]);
  const [certs, setCerts] = useState<{ id: number; studentId: number; certificateNumber: string; certificateType: string; purpose: string; issuedDate: string }[]>([]);
  const [students, setStudents] = useState<{ id: number; fullName: string }[]>([]);
  const [evForm, setEvForm] = useState({ title: "", eventType: "ACADEMIC", eventDate: new Date().toISOString().slice(0, 10), targetRoles: "ALL", description: "" });
  const [commForm, setCommForm] = useState({ category: "PARENT_TEACHER", subject: "", message: "" });
  const [certForm, setCertForm] = useState({ studentId: "1", certificateType: "BONAFIDE", purpose: "Official Verification" });

  const isAdmin = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL"].includes(user?.role || "");
  const canReply = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER", "RECEPTIONIST"].includes(user?.role || "");

  const load = () => {
    if (mode === "events") getData<typeof events>("/events").then(setEvents).catch(() => {});
    if (mode === "communications") getData<typeof comms>("/communications").then(setComms).catch(() => {});
    if (mode === "certificates") {
      getData<typeof certs>("/certificates").then(setCerts).catch(() => {});
      if (isAdmin || user?.role === "RECEPTIONIST") {
        getData<PagedResponse<{ id: number; fullName: string }>>("/students?size=100").then((r) => setStudents(r.content)).catch(() => {});
      }
    }
  };

  useEffect(() => { load(); }, [mode]);

  if (mode === "events") {
    return (
      <div className="space-y-6">
        {isAdmin && (
          <Panel title="Schedule School Event / Holiday">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/events", evForm).then(() => { notify("success", "Event published"); setEvForm({ ...evForm, title: "", description: "" }); load(); });
              }}
              className="grid sm:grid-cols-5 gap-2 text-xs"
            >
              <input required placeholder="Event Title" value={evForm.title} onChange={(e) => setEvForm({ ...evForm, title: e.target.value })} className="sm:col-span-2 px-3 py-2 border rounded-xl" />
              <select value={evForm.eventType} onChange={(e) => setEvForm({ ...evForm, eventType: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
                <option value="ACADEMIC">Academic</option><option value="HOLIDAY">Holiday</option><option value="PTM">PTM</option><option value="SPORTS">Sports</option><option value="CULTURAL">Cultural</option>
              </select>
              <input type="date" value={evForm.eventDate} onChange={(e) => setEvForm({ ...evForm, eventDate: e.target.value })} className="px-3 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add</button>
            </form>
          </Panel>
        )}
        <Panel title="School Events & Academic Calendar">
          <div className="grid md:grid-cols-2 gap-3">
            {events.map((ev) => (
              <div key={ev.id} className="p-4 rounded-xl border bg-blue-50/40 flex items-start gap-3">
                <Calendar className="w-5 h-5 text-blue-600 mt-0.5 shrink-0" />
                <div>
                  <div className="text-xs font-bold text-blue-700">{ev.eventDate} • {ev.eventType}</div>
                  <div className="font-bold text-sm">{ev.title}</div>
                  <div className="text-xs text-slate-600 mt-0.5">{ev.description}</div>
                </div>
              </div>
            ))}
          </div>
          {events.length === 0 && <EmptyState message="No upcoming school events." />}
        </Panel>
      </div>
    );
  }

  if (mode === "certificates") {
    return (
      <div className="space-y-6">
        {(isAdmin || user?.role === "RECEPTIONIST") && (
          <Panel title="Issue Official Student Certificate">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/certificates", { ...certForm, studentId: Number(certForm.studentId) })
                  .then(() => { notify("success", "Certificate issued"); load(); });
              }}
              className="grid sm:grid-cols-4 gap-3 text-sm"
            >
              <select value={certForm.studentId} onChange={(e) => setCertForm({ ...certForm, studentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
                {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
              </select>
              <select value={certForm.certificateType} onChange={(e) => setCertForm({ ...certForm, certificateType: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
                <option value="BONAFIDE">Bonafide Certificate</option>
                <option value="TRANSFER">Transfer Certificate (TC)</option>
                <option value="STUDY">Study Certificate</option>
                <option value="CHARACTER">Character Certificate</option>
              </select>
              <input required placeholder="Purpose" value={certForm.purpose} onChange={(e) => setCertForm({ ...certForm, purpose: e.target.value })} className="px-3 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Award className="w-4 h-4" /> Issue</button>
            </form>
          </Panel>
        )}
        <Panel title="Issued Certificates & PDF Downloads">
          <table className="w-full text-sm">
            <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Cert #</th><th className="py-2">Type</th><th className="py-2">Student #</th><th className="py-2">Issued Date</th><th className="py-2">Purpose</th><th className="py-2 text-right">PDF</th></tr></thead>
            <tbody className="divide-y">
              {certs.map((c) => (
                <tr key={c.id}>
                  <td className="py-2.5 font-mono text-xs font-semibold">{c.certificateNumber}</td>
                  <td className="py-2.5 text-xs font-bold text-blue-700">{c.certificateType}</td>
                  <td className="py-2.5 text-xs">#{c.studentId}</td>
                  <td className="py-2.5 text-xs">{c.issuedDate}</td>
                  <td className="py-2.5 text-xs">{c.purpose}</td>
                  <td className="py-2.5 text-right">
                    <button onClick={() => downloadBinary(`/certificates/${c.id}/pdf`, `${c.certificateNumber}.pdf`)} className="px-2.5 py-1 rounded-lg border text-xs inline-flex items-center gap-1 text-blue-700">
                      <Download className="w-3.5 h-3.5" /> Download PDF
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </Panel>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <Panel title="Parent-Teacher Communication & PTM Requests">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/communications", commForm).then(() => { notify("success", "Message sent"); setCommForm({ ...commForm, subject: "", message: "" }); load(); });
          }}
          className="grid sm:grid-cols-4 gap-2 mb-5 text-xs"
        >
          <select value={commForm.category} onChange={(e) => setCommForm({ ...commForm, category: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
            <option value="PARENT_TEACHER">Teacher Message</option><option value="PTM_REQUEST">PTM Meeting Request</option><option value="ENQUIRY">General Enquiry</option>
          </select>
          <input required placeholder="Subject" value={commForm.subject} onChange={(e) => setCommForm({ ...commForm, subject: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input required placeholder="Message details..." value={commForm.message} onChange={(e) => setCommForm({ ...commForm, message: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><MessageSquare className="w-3.5 h-3.5" /> Send</button>
        </form>

        <div className="space-y-3">
          {comms.map((c) => (
            <div key={c.id} className="p-4 rounded-xl border space-y-2">
              <div className="flex justify-between items-center"><span className="font-bold text-sm">{c.subject}</span><StatusBadge status={c.status} /></div>
              <p className="text-xs text-slate-600">{c.message}</p>
              {c.replyText && <div className="p-2.5 rounded-lg bg-blue-50 text-xs text-blue-900"><b>Reply:</b> {c.replyText}</div>}
              {canReply && !c.replyText && (
                <button
                  onClick={() => patchData(`/communications/${c.id}/reply`, { replyText: "Acknowledged. Scheduled for discussion.", status: "RESPONDED" }).then(load)}
                  className="px-3 py-1 rounded-lg bg-blue-600 text-white text-xs font-medium"
                >
                  Send Quick Response
                </button>
              )}
            </div>
          ))}
          {comms.length === 0 && <EmptyState message="No messages yet." />}
        </div>
      </Panel>
    </div>
  );
}
