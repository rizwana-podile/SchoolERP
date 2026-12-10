import React, { useEffect, useState } from "react";
import { Download, Plus } from "lucide-react";
import { downloadBinary, getData, patchData, postData, putData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { AuthUser, PagedResponse } from "../../types";

export function ReportsGovernanceFeature({ mode }: { mode: "schools" | "users" | "audit" | "settings" | "reports" }) {
  const { user, notify } = useAuth();
  const [schools, setSchools] = useState<{ id: number; code: string; name: string; city: string; affiliationBoard: string; subscriptionPlan: string; status: string }[]>([]);
  const [users, setUsers] = useState<AuthUser[]>([]);
  const [logs, setLogs] = useState<{ id: number; actorEmail: string; action: string; entityName: string; details: string; createdAt: string }[]>([]);
  const [settings, setSettings] = useState<{ id: number; settingKey: string; settingValue: string; description: string }[]>([]);
  const [schoolForm, setSchoolForm] = useState({ code: "", name: "", city: "", affiliationBoard: "CBSE", email: "", principalName: "" });
  const [userForm, setUserForm] = useState({ fullName: "", email: "", password: "", roleCode: "TEACHER" });
  const [settingForm, setSettingForm] = useState({ settingKey: "", settingValue: "", description: "" });

  const load = () => {
    if (mode === "schools") getData<typeof schools>("/schools").then(setSchools).catch(() => {});
    if (mode === "users") getData<PagedResponse<AuthUser>>("/users?size=50").then((r) => setUsers(r.content)).catch(() => {});
    if (mode === "audit") getData<PagedResponse<typeof logs[0]>>("/audit-logs?size=50").then((r) => setLogs(r.content)).catch(() => {});
    if (mode === "settings") getData<typeof settings>("/settings").then(setSettings).catch(() => {});
  };

  useEffect(() => { load(); }, [mode]);

  if (mode === "schools") {
    return (
      <div className="space-y-6">
        {user?.role === "SUPER_ADMIN" && (
          <Panel title="Register New School Institution">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/schools", schoolForm).then(() => { notify("success", "School registered"); setSchoolForm({ code: "", name: "", city: "", affiliationBoard: "CBSE", email: "", principalName: "" }); load(); }).catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-6 gap-2 text-xs"
            >
              <input required placeholder="Code (SCH-03)" value={schoolForm.code} onChange={(e) => setSchoolForm({ ...schoolForm, code: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="School Name" value={schoolForm.name} onChange={(e) => setSchoolForm({ ...schoolForm, name: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl" />
              <input required placeholder="City" value={schoolForm.city} onChange={(e) => setSchoolForm({ ...schoolForm, city: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <select value={schoolForm.affiliationBoard} onChange={(e) => setSchoolForm({ ...schoolForm, affiliationBoard: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                <option value="CBSE">CBSE</option><option value="ICSE">ICSE</option><option value="STATE_BOARD">State Board</option>
              </select>
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add</button>
            </form>
          </Panel>
        )}
        <Panel title="Schools & Campus Configuration">
          <table className="w-full text-sm">
            <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Code</th><th className="py-2">School Name</th><th className="py-2">Board</th><th className="py-2">City</th><th className="py-2">Plan</th><th className="py-2">Status</th><th className="py-2 text-right">Action</th></tr></thead>
            <tbody className="divide-y">
              {schools.map((s) => (
                <tr key={s.id}>
                  <td className="py-2.5 font-mono text-xs font-semibold">{s.code}</td>
                  <td className="py-2.5 font-bold">{s.name}</td>
                  <td className="py-2.5 text-xs">{s.affiliationBoard}</td>
                  <td className="py-2.5 text-xs">{s.city}</td>
                  <td className="py-2.5 text-xs">{s.subscriptionPlan}</td>
                  <td className="py-2.5"><StatusBadge status={s.status} /></td>
                  <td className="py-2.5 text-right">
                    {user?.role === "SUPER_ADMIN" && (
                      <button
                        onClick={() => patchData(`/schools/${s.id}/status`, { status: s.status === "ACTIVE" ? "INACTIVE" : "ACTIVE" }).then(load)}
                        className="px-2.5 py-1 rounded-lg border text-xs"
                      >
                        {s.status === "ACTIVE" ? "Deactivate" : "Activate"}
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

  if (mode === "users") {
    return (
      <div className="space-y-6">
        <Panel title="Create User & Assign Role">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/users", userForm).then(() => { notify("success", "User created"); setUserForm({ fullName: "", email: "", password: "", roleCode: "TEACHER" }); load(); }).catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-5 gap-2 text-xs"
            >
              <input required placeholder="Full Name" value={userForm.fullName} onChange={(e) => setUserForm({ ...userForm, fullName: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required type="email" placeholder="Email" value={userForm.email} onChange={(e) => setUserForm({ ...userForm, email: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required minLength={6} type="password" placeholder="Temp Password (min 6)" value={userForm.password} onChange={(e) => setUserForm({ ...userForm, password: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <select value={userForm.roleCode} onChange={(e) => setUserForm({ ...userForm, roleCode: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              {["SCHOOL_ADMIN", "PRINCIPAL", "TEACHER", "ACCOUNTANT", "HR_MANAGER", "LIBRARIAN", "TRANSPORT_MANAGER", "RECEPTIONIST", "HOSTEL_WARDEN", "PARENT", "STUDENT"].map((r) => (
                <option key={r} value={r}>{r}</option>
              ))}
            </select>
            <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Create User</button>
          </form>
        </Panel>
        <Panel title="User Directory & RBAC">
          <table className="w-full text-sm">
            <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Name</th><th className="py-2">Email</th><th className="py-2">Role</th><th className="py-2">Status</th><th className="py-2 text-right">Action</th></tr></thead>
            <tbody className="divide-y">
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="py-2 font-semibold">{u.fullName}</td>
                  <td className="py-2 text-xs font-mono">{u.email}</td>
                  <td className="py-2 text-xs font-bold text-blue-700">{u.role}</td>
                  <td className="py-2"><StatusBadge status={u.status} /></td>
                  <td className="py-2 text-right">
                    <button onClick={() => patchData(`/users/${u.id}/status`, { status: u.status === "ACTIVE" ? "INACTIVE" : "ACTIVE" }).then(load)} className="px-2 py-1 rounded border text-xs">
                      Toggle Status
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

  if (mode === "audit") {
    return (
      <Panel title="Immutable Audit Logs">
        <table className="w-full text-xs">
          <thead><tr className="text-left text-slate-500 border-b"><th className="py-2">Actor</th><th className="py-2">Action</th><th className="py-2">Entity</th><th className="py-2">Details</th><th className="py-2">Timestamp</th></tr></thead>
          <tbody className="divide-y">
            {logs.map((l) => (
              <tr key={l.id}><td className="py-2 font-mono">{l.actorEmail}</td><td className="py-2 font-bold text-blue-700">{l.action}</td><td className="py-2">{l.entityName}</td><td className="py-2">{l.details}</td><td className="py-2 font-mono">{new Date(l.createdAt).toLocaleString()}</td></tr>
            ))}
          </tbody>
        </table>
      </Panel>
    );
  }

  if (mode === "settings") {
    return (
      <Panel title="Platform & School Settings">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            putData("/settings", settingForm).then(() => { notify("success", "Setting saved"); setSettingForm({ settingKey: "", settingValue: "", description: "" }); load(); });
          }}
          className="grid sm:grid-cols-4 gap-2 mb-4 text-xs"
        >
          <input required placeholder="Setting Key" value={settingForm.settingKey} onChange={(e) => setSettingForm({ ...settingForm, settingKey: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input required placeholder="Value" value={settingForm.settingValue} onChange={(e) => setSettingForm({ ...settingForm, settingValue: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <input placeholder="Description" value={settingForm.description} onChange={(e) => setSettingForm({ ...settingForm, description: e.target.value })} className="px-3 py-2 border rounded-xl" />
          <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Save Setting</button>
        </form>
        <div className="space-y-2 text-xs">
          {settings.map((s) => (
            <div key={s.id} className="p-3 rounded-xl border flex justify-between">
              <div><b className="font-mono">{s.settingKey}</b> — <span className="text-slate-500">{s.description}</span></div>
              <div className="font-bold text-blue-700">{s.settingValue}</div>
            </div>
          ))}
        </div>
      </Panel>
    );
  }

  const reportTypes = [
    { key: "students", label: "Student Directory Report" },
    { key: "fees", label: "Fee Collection & Outstanding Report" },
    { key: "attendance", label: "Daily Attendance Report" },
    { key: "payroll", label: "Payroll & Salary Report" },
    { key: "library", label: "Library Catalog Report" },
    { key: "inventory", label: "Inventory Stock Report" },
  ];

  return (
    <Panel title="Enterprise Reports & Data Exports" subtitle="Download live database reports in PDF, Excel (.xlsx), or CSV">
      <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
        {reportTypes.map((r) => (
          <div key={r.key} className="p-4 rounded-2xl border bg-slate-50/70 space-y-3">
            <div className="font-bold text-sm">{r.label}</div>
            <div className="flex flex-wrap gap-2">
              <button onClick={() => downloadBinary(`/reports/export?type=${r.key}&format=pdf`, `scholario-${r.key}.pdf`)} className="px-3 py-1.5 rounded-xl bg-blue-600 text-white text-xs font-semibold inline-flex items-center gap-1">
                <Download className="w-3.5 h-3.5" /> PDF
              </button>
              <button onClick={() => downloadBinary(`/reports/export?type=${r.key}&format=xlsx`, `scholario-${r.key}.xlsx`)} className="px-3 py-1.5 rounded-xl bg-emerald-600 text-white text-xs font-semibold inline-flex items-center gap-1">
                <Download className="w-3.5 h-3.5" /> Excel
              </button>
              <button onClick={() => downloadBinary(`/reports/export?type=${r.key}&format=csv`, `scholario-${r.key}.csv`)} className="px-3 py-1.5 rounded-xl border bg-white text-xs font-semibold inline-flex items-center gap-1">
                <Download className="w-3.5 h-3.5" /> CSV
              </button>
            </div>
          </div>
        ))}
      </div>
    </Panel>
  );
}
