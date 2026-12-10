import React, { useEffect, useState } from "react";
import { Download, Plus } from "lucide-react";
import { downloadBinary, getData, patchData, postData } from "../../services/api";
import { EmptyState, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function HrPayrollFeature({ mode = "hr" }: { mode?: "hr" | "payroll" }) {
  const { user, notify } = useAuth();
  const [employees, setEmployees] = useState<{ id: number; employeeCode: string; fullName: string; designation: string; staffType: string; joiningDate: string; status: string }[]>([]);
  const [staffAttendance, setStaffAttendance] = useState<{ id: number; employeeId: number; attendanceDate: string; status: string; remarks?: string }[]>([]);
  const [leaves, setLeaves] = useState<{ id: number; employeeId: number; leaveType: string; startDate: string; endDate: string; daysCount: number; reason: string; status: string }[]>([]);
  const [payrolls, setPayrolls] = useState<{ id: number; employeeId: number; payMonth: number; payYear: number; basicSalary: number; netSalary: number; status: string }[]>([]);
  const [empForm, setEmpForm] = useState({ employeeCode: "", fullName: "", email: "", designation: "", staffType: "NON_TEACHING", joiningDate: new Date().toISOString().slice(0, 10) });
  const [salForm, setSalForm] = useState({ employeeId: "1", basicSalary: "35000", hraAllowance: "8000", otherAllowances: "2000", pfDeduction: "1800", taxDeduction: "1500" });
  const [attForm, setAttForm] = useState({ employeeId: "1", attendanceDate: new Date().toISOString().slice(0, 10), status: "PRESENT", remarks: "" });
  const [leaveForm, setLeaveForm] = useState({ leaveType: "CASUAL", startDate: new Date().toISOString().slice(0, 10), endDate: new Date().toISOString().slice(0, 10), daysCount: "1", reason: "" });
  const [payForm, setPayForm] = useState({ employeeId: "1", payMonth: String(new Date().getMonth() + 1), payYear: String(new Date().getFullYear()), bonus: "0" });

  const isHr = ["SUPER_ADMIN", "SCHOOL_ADMIN", "HR_MANAGER"].includes(user?.role || "");
  const canApproveLeave = ["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "HR_MANAGER"].includes(user?.role || "");

  const load = () => {
    if (isHr) {
      getData<typeof employees>("/hr/employees").then(setEmployees).catch(() => {});
      getData<typeof staffAttendance>("/hr/attendance").then(setStaffAttendance).catch(() => {});
    }
    getData<typeof leaves>("/hr/leaves").then(setLeaves).catch(() => {});
    getData<typeof payrolls>("/payroll").then(setPayrolls).catch(() => {});
  };

  useEffect(() => { load(); }, [mode]);

  return (
    <div className="space-y-6">
      {mode === "hr" && isHr && (
        <Panel title="Register Employee">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/hr/employees", empForm).then(() => { notify("success", "Employee registered"); setEmpForm({ ...empForm, employeeCode: "", fullName: "", email: "", designation: "" }); load(); }).catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-6 gap-2 text-xs"
          >
            <input required placeholder="Code (EMP-102)" value={empForm.employeeCode} onChange={(e) => setEmpForm({ ...empForm, employeeCode: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <input required placeholder="Full Name" value={empForm.fullName} onChange={(e) => setEmpForm({ ...empForm, fullName: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <input required type="email" placeholder="Email" value={empForm.email} onChange={(e) => setEmpForm({ ...empForm, email: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <input required placeholder="Designation" value={empForm.designation} onChange={(e) => setEmpForm({ ...empForm, designation: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
            <select value={empForm.staffType} onChange={(e) => setEmpForm({ ...empForm, staffType: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              <option value="TEACHING">Teaching</option><option value="NON_TEACHING">Non-Teaching</option>
            </select>
            <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add</button>
          </form>
        </Panel>
      )}

      {mode === "hr" && isHr && (
        <Panel title="Employee Directory">
          <table className="w-full text-sm">
            <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Code</th><th className="py-2">Name</th><th className="py-2">Designation</th><th className="py-2">Type</th><th className="py-2">Joined</th><th className="py-2">Status</th></tr></thead>
            <tbody className="divide-y">
              {employees.map((e) => (
                <tr key={e.id}><td className="py-2 font-mono text-xs">{e.employeeCode}</td><td className="py-2 font-semibold">{e.fullName}</td><td className="py-2 text-xs">{e.designation}</td><td className="py-2 text-xs">{e.staffType}</td><td className="py-2 text-xs">{e.joiningDate}</td><td className="py-2"><StatusBadge status={e.status} /></td></tr>
              ))}
            </tbody>
          </table>
        </Panel>
      )}

      {mode === "hr" && isHr && (
        <div className="grid lg:grid-cols-2 gap-6">
          <Panel title="Configure Employee Salary Structure">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/hr/salary-structures", {
                  employeeId: Number(salForm.employeeId),
                  basicSalary: Number(salForm.basicSalary),
                  hraAllowance: Number(salForm.hraAllowance),
                  otherAllowances: Number(salForm.otherAllowances),
                  pfDeduction: Number(salForm.pfDeduction),
                  taxDeduction: Number(salForm.taxDeduction),
                })
                  .then(() => { notify("success", "Salary structure saved"); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid grid-cols-3 gap-2 text-xs"
            >
              <select value={salForm.employeeId} onChange={(e) => setSalForm({ ...salForm, employeeId: e.target.value })} className="col-span-3 px-2.5 py-2 border rounded-xl bg-white">
                {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName} ({e.employeeCode})</option>)}
              </select>
              <input type="number" min={0} placeholder="Basic" value={salForm.basicSalary} onChange={(e) => setSalForm({ ...salForm, basicSalary: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input type="number" min={0} placeholder="HRA" value={salForm.hraAllowance} onChange={(e) => setSalForm({ ...salForm, hraAllowance: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input type="number" min={0} placeholder="Allowances" value={salForm.otherAllowances} onChange={(e) => setSalForm({ ...salForm, otherAllowances: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input type="number" min={0} placeholder="PF Ded." value={salForm.pfDeduction} onChange={(e) => setSalForm({ ...salForm, pfDeduction: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input type="number" min={0} placeholder="Tax Ded." value={salForm.taxDeduction} onChange={(e) => setSalForm({ ...salForm, taxDeduction: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Save Salary</button>
            </form>
          </Panel>

          <Panel title="Staff Daily Attendance">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/hr/attendance", { ...attForm, employeeId: Number(attForm.employeeId) })
                  .then(() => { notify("success", "Staff attendance marked"); setAttForm({ ...attForm, remarks: "" }); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid grid-cols-4 gap-2 text-xs mb-3"
            >
              <select value={attForm.employeeId} onChange={(e) => setAttForm({ ...attForm, employeeId: e.target.value })} className="col-span-2 px-2.5 py-2 border rounded-xl bg-white">
                {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
              </select>
              <select value={attForm.status} onChange={(e) => setAttForm({ ...attForm, status: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                <option value="PRESENT">Present</option><option value="ABSENT">Absent</option><option value="HALF_DAY">Half-Day</option>
              </select>
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Record</button>
            </form>
            <div className="max-h-32 overflow-y-auto space-y-1 text-xs">
              {staffAttendance.slice(0, 6).map((a) => (
                <div key={a.id} className="flex justify-between p-1.5 rounded bg-slate-50">
                  <span>Emp #{a.employeeId} ({a.attendanceDate})</span>
                  <StatusBadge status={a.status} />
                </div>
              ))}
            </div>
          </Panel>
        </div>
      )}

      <Panel title="Leave Requests & Approvals">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/hr/leaves", { ...leaveForm, daysCount: Number(leaveForm.daysCount) }).then(() => { notify("success", "Leave submitted"); setLeaveForm({ ...leaveForm, reason: "" }); load(); }).catch((er) => notify("error", er.message));
          }}
          className="grid sm:grid-cols-6 gap-2 mb-4 text-xs"
        >
          <select value={leaveForm.leaveType} onChange={(e) => setLeaveForm({ ...leaveForm, leaveType: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
            <option value="CASUAL">Casual</option><option value="SICK">Sick</option><option value="UNPAID">Unpaid</option>
          </select>
          <input type="date" value={leaveForm.startDate} onChange={(e) => setLeaveForm({ ...leaveForm, startDate: e.target.value, endDate: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
          <input type="number" min={1} value={leaveForm.daysCount} onChange={(e) => setLeaveForm({ ...leaveForm, daysCount: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
          <input required placeholder="Reason" value={leaveForm.reason} onChange={(e) => setLeaveForm({ ...leaveForm, reason: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl" />
          <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Apply Leave</button>
        </form>
        <div className="space-y-2 text-xs">
          {leaves.map((l) => (
            <div key={l.id} className="p-2.5 rounded-xl border flex justify-between items-center">
              <div><b>Emp #{l.employeeId}</b> ({l.leaveType}, {l.daysCount}d from {l.startDate}): {l.reason}</div>
              <div className="flex items-center gap-2">
                <StatusBadge status={l.status} />
                {canApproveLeave && l.status === "PENDING" && (
                  <>
                    <button onClick={() => patchData(`/hr/leaves/${l.id}`, { status: "APPROVED" }).then(load)} className="px-2 py-0.5 rounded bg-emerald-600 text-white">Approve</button>
                    <button onClick={() => patchData(`/hr/leaves/${l.id}`, { status: "REJECTED" }).then(load)} className="px-2 py-0.5 rounded bg-rose-600 text-white">Reject</button>
                  </>
                )}
              </div>
            </div>
          ))}
          {leaves.length === 0 && <EmptyState message="No leave requests." />}
        </div>
      </Panel>

      <Panel title="Payroll & Salary Payslips" subtitle="Prevents duplicate payroll runs per employee/month; computes unpaid leave deductions">
        {isHr && (
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/payroll/process", { employeeId: Number(payForm.employeeId), payMonth: Number(payForm.payMonth), payYear: Number(payForm.payYear), bonus: Number(payForm.bonus) })
                .then(() => { notify("success", "Payroll processed"); load(); })
                .catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-5 gap-2 mb-4 text-xs"
          >
            <select value={payForm.employeeId} onChange={(e) => setPayForm({ ...payForm, employeeId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
              {employees.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
            <input type="number" min={1} max={12} value={payForm.payMonth} onChange={(e) => setPayForm({ ...payForm, payMonth: e.target.value })} placeholder="Month" className="px-2.5 py-2 border rounded-xl" />
            <input type="number" min={2024} value={payForm.payYear} onChange={(e) => setPayForm({ ...payForm, payYear: e.target.value })} placeholder="Year" className="px-2.5 py-2 border rounded-xl" />
            <input type="number" min={0} value={payForm.bonus} onChange={(e) => setPayForm({ ...payForm, bonus: e.target.value })} placeholder="Bonus" className="px-2.5 py-2 border rounded-xl" />
            <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Run Payroll</button>
          </form>
        )}
        <table className="w-full text-sm">
          <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Emp #</th><th className="py-2">Period</th><th className="py-2">Basic</th><th className="py-2">Net Salary</th><th className="py-2">Status</th><th className="py-2 text-right">Payslip</th></tr></thead>
          <tbody className="divide-y">
            {payrolls.map((p) => (
              <tr key={p.id}>
                <td className="py-2 text-xs">#{p.employeeId}</td>
                <td className="py-2 text-xs font-mono">{p.payMonth}/{p.payYear}</td>
                <td className="py-2 text-xs">INR {p.basicSalary.toLocaleString()}</td>
                <td className="py-2 font-bold">INR {p.netSalary.toLocaleString()}</td>
                <td className="py-2"><StatusBadge status={p.status} /></td>
                <td className="py-2 text-right space-x-1.5">
                  {isHr && p.status !== "PAID" && (
                    <button onClick={() => patchData(`/payroll/${p.id}/approve`).then(load)} className="px-2 py-1 rounded bg-emerald-600 text-white text-xs">Approve</button>
                  )}
                  <button onClick={() => downloadBinary(`/payroll/${p.id}/payslip/pdf`, `payslip-${p.id}.pdf`)} className="px-2.5 py-1 rounded-lg border text-xs inline-flex items-center gap-1 text-blue-700">
                    <Download className="w-3.5 h-3.5" /> PDF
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
