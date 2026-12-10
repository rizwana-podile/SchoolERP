import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Award, BookOpen, Building2, Bus, CheckSquare, ClipboardList,
  CreditCard, GraduationCap, Hotel, Package, Users, Wallet,
} from "lucide-react";
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { getData } from "../../services/api";
import { KpiCard, Panel } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import { ROLE_LABELS, ROLE_SLUGS } from "../../routes/roleConfig";

export function RoleDashboard() {
  const { user } = useAuth();
  const [data, setData] = useState<{
    role: string;
    kpis: Record<string, number>;
    chartData: Record<string, unknown>[];
    secondaryChart: Record<string, unknown>[];
    demoModeNotice: boolean;
  } | null>(null);
  const [studentSummary, setStudentSummary] = useState<Record<string, unknown> | null>(null);

  useEffect(() => {
    getData<NonNullable<typeof data>>("/analytics/dashboard").then(setData).catch(() => {});
    if (user?.role === "STUDENT") {
      Promise.all([
        getData<{ id: number; fullName: string }[]>("/students?page=0&size=1"),
        getData<unknown[]>("/fees/invoices"),
        getData<unknown[]>("/homework"),
        getData<unknown[]>("/exams/report-cards"),
      ]).then(([st, inv, hw, rc]) => {
        const stuId = (st as unknown as { content?: { id: number }[] })?.content?.[0]?.id;
        setStudentSummary({ invoices: inv.length, homework: hw.length, reportCards: rc.length, stuId });
      }).catch(() => {});
    } else if (user?.role === "PARENT") {
      Promise.all([
        getData<unknown[]>("/parents/my-children"),
        getData<unknown[]>("/fees/invoices"),
        getData<unknown[]>("/exams/report-cards"),
      ]).then(([kids, inv, rc]) => {
        setStudentSummary({ children: kids.length, invoices: inv.length, reportCards: rc.length });
      }).catch(() => {});
    }
  }, [user?.role]);

  if (!user) return null;
  const k = data?.kpis || {};
  const slug = ROLE_SLUGS[user.role];

  const renderTiles = () => {
    switch (user.role) {
      case "SUPER_ADMIN":
        return (
          <>
            <KpiCard label="Total Schools" value={k.totalSchools ?? 0} hint={`${k.activeSchools ?? 0} active campuses`} icon={Building2} />
            <KpiCard label="Total Students" value={k.totalStudents ?? 0} hint="Across all institutions" icon={GraduationCap} accent="indigo" />
            <KpiCard label="Platform Users" value={k.totalUsers ?? 0} hint="12-role RBAC directory" icon={Users} accent="emerald" />
            <KpiCard label="Active Schools" value={k.activeSchools ?? 0} hint="Subscription status healthy" icon={Award} accent="amber" />
          </>
        );
      case "STUDENT":
        return (
          <>
            <KpiCard label="Fee Invoices" value={Number(studentSummary?.invoices ?? 0)} hint="Personal billing ledger" icon={CreditCard} />
            <KpiCard label="Active Homework" value={Number(studentSummary?.homework ?? 0)} hint="Assigned to your section" icon={BookOpen} accent="indigo" />
            <KpiCard label="Report Cards" value={Number(studentSummary?.reportCards ?? 0)} hint="Published exam results" icon={Award} accent="emerald" />
            <KpiCard label="School Classes" value={k.totalClasses ?? 0} hint="Academic session active" icon={GraduationCap} accent="amber" />
          </>
        );
      case "PARENT":
        return (
          <>
            <KpiCard label="Linked Children" value={Number(studentSummary?.children ?? 0)} hint="Verified guardian link" icon={Users} />
            <KpiCard label="Fee Invoices" value={Number(studentSummary?.invoices ?? 0)} hint="Online & receipt history" icon={CreditCard} accent="indigo" />
            <KpiCard label="Published Results" value={Number(studentSummary?.reportCards ?? 0)} hint="Download PDF report cards" icon={Award} accent="emerald" />
            <KpiCard label="Upcoming Exams" value={k.upcomingExams ?? 0} hint="Academic calendar" icon={CheckSquare} accent="amber" />
          </>
        );
      case "ACCOUNTANT":
        return (
          <>
            <KpiCard label="Fee Collected" value={`INR ${Number(k.feeCollected ?? 0).toLocaleString()}`} hint="Verified settlements" icon={CreditCard} accent="emerald" />
            <KpiCard label="Outstanding Fees" value={`INR ${Number(k.feeOutstanding ?? 0).toLocaleString()}`} hint="Pending student dues" icon={Wallet} accent="amber" />
            <KpiCard label="School Expenses" value={`INR ${Number(k.totalExpenses ?? 0).toLocaleString()}`} hint="Operational expenditure" icon={Package} />
            <KpiCard label="Total Refunds" value={`INR ${Number(k.totalRefunds ?? 0).toLocaleString()}`} hint="Processed & requested" icon={Award} accent="indigo" />
          </>
        );
      case "HR_MANAGER":
        return (
          <>
            <KpiCard label="Total Employees" value={k.totalEmployees ?? 0} hint="Teaching & non-teaching" icon={Users} />
            <KpiCard label="Total Teachers" value={k.totalTeachers ?? 0} hint="Academic faculty" icon={GraduationCap} accent="indigo" />
            <KpiCard label="Classes Active" value={k.totalClasses ?? 0} hint="Staff allocation scope" icon={Building2} accent="emerald" />
            <KpiCard label="Monthly Payroll" value="Active" hint="Salary & payslip engine" icon={Wallet} accent="amber" />
          </>
        );
      case "LIBRARIAN":
        return (
          <>
            <KpiCard label="Catalog Titles" value={k.libraryBooks ?? 0} hint="Registered ISBN books" icon={BookOpen} />
            <KpiCard label="Active Issues" value={k.issuedBooks ?? 0} hint="Borrowed by students & staff" icon={ClipboardList} accent="amber" />
            <KpiCard label="Total Students" value={k.totalStudents ?? 0} hint="Eligible borrowers" icon={GraduationCap} accent="emerald" />
            <KpiCard label="Total Teachers" value={k.totalTeachers ?? 0} hint="Faculty members" icon={Users} accent="indigo" />
          </>
        );
      case "TRANSPORT_MANAGER":
        return (
          <>
            <KpiCard label="Active Routes" value={k.transportRoutes ?? 0} hint="Morning & afternoon trips" icon={Bus} />
            <KpiCard label="Total Students" value={k.totalStudents ?? 0} hint="School strength" icon={GraduationCap} accent="indigo" />
            <KpiCard label="GPS Mode" value="Demo" hint="Simulated when no GPS provider" icon={ClipboardList} accent="amber" />
            <KpiCard label="Fleet Status" value="Operational" hint="Capacity enforcement ON" icon={Award} accent="emerald" />
          </>
        );
      case "HOSTEL_WARDEN":
        return (
          <>
            <KpiCard label="Hostel Rooms" value={k.hostelRooms ?? 0} hint="Capacity tracked" icon={Hotel} />
            <KpiCard label="Total Students" value={k.totalStudents ?? 0} hint="Resident candidates" icon={GraduationCap} accent="indigo" />
            <KpiCard label="Attendance Today" value={k.todayPresent ?? 0} hint="School roll call" icon={CheckSquare} accent="emerald" />
            <KpiCard label="Allocation Guard" value="Strict" hint="Zero over-capacity" icon={Award} accent="amber" />
          </>
        );
      default:
        return (
          <>
            <KpiCard label="Total Students" value={k.totalStudents ?? 0} hint={`${k.totalClasses ?? 0} active classes`} icon={GraduationCap} />
            <KpiCard label="Faculty Teachers" value={k.totalTeachers ?? 0} hint={`${k.totalEmployees ?? 0} total staff`} icon={Users} accent="indigo" />
            <KpiCard label="Today's Present" value={`${k.todayPresent ?? 0} / ${k.todayAttendanceTotal ?? 0}`} hint="Daily attendance roll" icon={CheckSquare} accent="emerald" />
            <KpiCard label="Pending Admissions" value={k.pendingAdmissions ?? 0} hint={`Fee Collected: INR ${Number(k.feeCollected ?? 0).toLocaleString()}`} icon={ClipboardList} accent="amber" />
          </>
        );
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white dark:bg-slate-900 border border-blue-100 dark:border-slate-800 rounded-2xl p-6 flex flex-wrap items-center justify-between gap-4 shadow-sm">
        <div>
          <span className="inline-flex px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-700 text-xs font-bold uppercase tracking-wider">
            {ROLE_LABELS[user.role]} Workspace
          </span>
          <h2 className="text-xl sm:text-2xl font-bold mt-2 text-slate-900 dark:text-white">
            Welcome back, {user.fullName}
          </h2>
          <p className="text-sm text-slate-600 dark:text-slate-400 mt-0.5">
            {user.schoolName} — Live database metrics and operational tools.
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link
            to={`/${slug}/${
              user.role === "SUPER_ADMIN" ? "schools"
              : user.role === "RECEPTIONIST" ? "admissions"
              : user.role === "ACCOUNTANT" || user.role === "PARENT" ? "fees"
              : user.role === "HR_MANAGER" ? "payroll"
              : user.role === "LIBRARIAN" ? "library"
              : user.role === "TRANSPORT_MANAGER" ? "transport"
              : user.role === "HOSTEL_WARDEN" ? "hostel"
              : user.role === "TEACHER" ? "attendance"
              : "students"
            }`}
            className="px-4 py-2.5 rounded-xl bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold shadow-sm"
          >
            Open Primary Module →
          </Link>
        </div>
      </div>

      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">{renderTiles()}</div>

      <div className="grid lg:grid-cols-2 gap-6">
        <Panel
          title={user.role === "SUPER_ADMIN" ? "School-Wise Student Distribution" : "Fee Collection vs Outstanding (INR)"}
          subtitle="Live database aggregation"
        >
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data?.chartData || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey={user.role === "SUPER_ADMIN" ? "students" : "amount"} fill="#2563EB" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Panel>

        <Panel title="Class-Wise Enrollment Breakdown" subtitle="Active students per class">
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data?.secondaryChart?.length ? data.secondaryChart : data?.chartData || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey={data?.secondaryChart?.length ? "students" : "teachers"} fill="#0EA5E9" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Panel>
      </div>
    </div>
  );
}
