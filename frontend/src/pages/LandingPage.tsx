import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { ArrowRight, Award, BookOpen, Building2, CheckCircle2, CreditCard, GraduationCap, ShieldCheck, Users } from "lucide-react";
import { getData, postData } from "../services/api";

export function LandingPage() {
  const [schools, setSchools] = useState<{ id: number; name: string; city: string; affiliationBoard: string }[]>([]);
  const [submittedApp, setSubmittedApp] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [form, setForm] = useState({
    schoolId: "1",
    applicantName: "",
    dateOfBirth: "2012-06-15",
    gender: "FEMALE",
    parentName: "",
    parentPhone: "",
    parentEmail: "",
    previousSchool: "",
    previousGrade: "Grade 8",
  });

  useEffect(() => {
    getData<typeof schools>("/public/schools").then((list) => {
      setSchools(list);
      if (list.length > 0) setForm((f) => ({ ...f, schoolId: String(list[0].id) }));
    }).catch(() => {});
  }, []);

  const submitApplication = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      const res = await postData<{ applicationNumber: string }>("/public/admissions", {
        ...form,
        schoolId: Number(form.schoolId),
      });
      setSubmittedApp(res.applicationNumber);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to submit application");
    }
  };

  return (
    <div className="min-h-screen bg-white text-slate-900">
      <header className="border-b border-slate-200 bg-white/95 sticky top-0 z-30 backdrop-blur">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-blue-600 text-white flex items-center justify-center font-bold">SC</div>
            <div>
              <div className="font-bold text-base tracking-tight text-slate-900">SCHOLARIO</div>
              <div className="text-[11px] text-blue-600 font-medium">Enterprise School ERP</div>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <Link to="/register" className="text-sm font-medium text-slate-600 hover:text-blue-600">Parent Register</Link>
            <Link to="/login" className="px-4 py-2 rounded-xl bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold inline-flex items-center gap-1.5 shadow-sm">
              Sign In <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </header>

      <section className="bg-blue-50/70 border-b border-blue-100 py-14 px-4 sm:px-6">
        <div className="max-w-7xl mx-auto grid lg:grid-cols-12 gap-10 items-center">
          <div className="lg:col-span-7 space-y-5">
            <span className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white border border-blue-200 text-xs font-semibold text-blue-700">
              <ShieldCheck className="w-4 h-4" /> Multi-School • CBSE / ICSE / State Board Ready
            </span>
            <h1 className="text-3xl sm:text-5xl font-extrabold text-slate-900 tracking-tight leading-tight">
              Unified Academic, Finance & Campus ERP for Modern Schools
            </h1>
            <p className="text-base text-slate-600 max-w-2xl">
              Manage admissions, student lifecycle, conflict-free timetables, attendance, exams & OpenPDF report cards,
              Razorpay sandbox fee verification, LMS, library, transport, hostel, and payroll across 12 role-isolated workspaces.
            </p>
            <div className="flex flex-wrap gap-3 pt-2">
              <Link to="/login" className="px-5 py-3 rounded-xl bg-blue-600 hover:bg-blue-700 text-white font-semibold text-sm inline-flex items-center gap-2 shadow">
                Launch Role Portal <ArrowRight className="w-4 h-4" />
              </Link>
              <a href="#apply" className="px-5 py-3 rounded-xl bg-white border border-slate-200 hover:border-blue-300 text-slate-700 font-semibold text-sm">
                Online Admission Enquiry
              </a>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-4">
              {[
                { icon: Users, label: "12 Role Dashboards" },
                { icon: GraduationCap, label: "Full Student Lifecycle" },
                { icon: CreditCard, label: "HMAC Verified Fees" },
                { icon: Award, label: "OpenPDF & Excel Exports" },
              ].map((f) => (
                <div key={f.label} className="bg-white rounded-xl p-3 border border-blue-100 flex items-center gap-2 text-xs font-semibold text-slate-700">
                  <f.icon className="w-4 h-4 text-blue-600 shrink-0" />
                  <span>{f.label}</span>
                </div>
              ))}
            </div>
          </div>

          <div id="apply" className="lg:col-span-5 bg-white rounded-2xl border border-blue-100 shadow-lg p-6">
            <h2 className="text-lg font-bold text-slate-900">Online Admission Application</h2>
            <p className="text-xs text-slate-500 mt-0.5 mb-4">Submit directly to the school admissions desk database.</p>

            {submittedApp ? (
              <div className="p-4 rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-800 space-y-2">
                <div className="flex items-center gap-2 font-bold text-sm"><CheckCircle2 className="w-5 h-5" /> Application Submitted!</div>
                <p className="text-xs">Reference Number: <b className="font-mono">{submittedApp}</b>. The Admission Officer can now verify documents and enroll the student.</p>
                <button onClick={() => setSubmittedApp(null)} className="text-xs underline font-semibold">Submit Another Application</button>
              </div>
            ) : (
              <form onSubmit={submitApplication} className="space-y-3 text-sm">
                {error && <div className="p-2.5 rounded-lg bg-rose-50 text-rose-700 text-xs">{error}</div>}
                <div>
                  <label className="text-xs font-semibold text-slate-700">Select School</label>
                  <select value={form.schoolId} onChange={(e) => setForm({ ...form, schoolId: e.target.value })} className="mt-1 w-full px-3 py-2 border rounded-xl bg-white text-sm">
                    {schools.map((s) => (
                      <option key={s.id} value={s.id}>{s.name} ({s.affiliationBoard} • {s.city})</option>
                    ))}
                    {schools.length === 0 && <option value="1">Scholario Public Academy (Demo)</option>}
                  </select>
                </div>
                <div className="grid grid-cols-2 gap-2">
                  <input required placeholder="Student Full Name" value={form.applicantName} onChange={(e) => setForm({ ...form, applicantName: e.target.value })} className="px-3 py-2 border rounded-xl" />
                  <input required type="date" value={form.dateOfBirth} onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} className="px-3 py-2 border rounded-xl" />
                </div>
                <div className="grid grid-cols-2 gap-2">
                  <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
                    <option value="FEMALE">Female</option><option value="MALE">Male</option><option value="OTHER">Other</option>
                  </select>
                  <input placeholder="Previous Grade (e.g. Grade 8)" value={form.previousGrade} onChange={(e) => setForm({ ...form, previousGrade: e.target.value })} className="px-3 py-2 border rounded-xl" />
                </div>
                <input required placeholder="Parent / Guardian Name" value={form.parentName} onChange={(e) => setForm({ ...form, parentName: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
                <div className="grid grid-cols-2 gap-2">
                  <input required type="email" placeholder="Parent Email" value={form.parentEmail} onChange={(e) => setForm({ ...form, parentEmail: e.target.value })} className="px-3 py-2 border rounded-xl" />
                  <input required placeholder="Parent Phone" value={form.parentPhone} onChange={(e) => setForm({ ...form, parentPhone: e.target.value })} className="px-3 py-2 border rounded-xl" />
                </div>
                <input placeholder="Previous School Name" value={form.previousSchool} onChange={(e) => setForm({ ...form, previousSchool: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
                <button className="w-full py-2.5 rounded-xl bg-blue-600 hover:bg-blue-700 text-white font-semibold">
                  Submit Admission Application
                </button>
              </form>
            )}
          </div>
        </div>
      </section>

      <section className="max-w-7xl mx-auto py-12 px-4 sm:px-6 grid md:grid-cols-3 gap-6">
        <div className="p-6 rounded-2xl border border-slate-200 bg-white">
          <Building2 className="w-6 h-6 text-blue-600 mb-3" />
          <h3 className="font-bold text-base">Multi-School Data Isolation</h3>
          <p className="text-xs text-slate-600 mt-1">Independent academic years, CBSE/ICSE/State Board grading scales, and tenant-isolated student & financial records.</p>
        </div>
        <div className="p-6 rounded-2xl border border-slate-200 bg-white">
          <BookOpen className="w-6 h-6 text-blue-600 mb-3" />
          <h3 className="font-bold text-base">Academic & LMS Engine</h3>
          <p className="text-xs text-slate-600 mt-1">Conflict-checked timetables, daily attendance with parent alerts, marks verification, report cards, homework, and library management.</p>
        </div>
        <div className="p-6 rounded-2xl border border-slate-200 bg-white">
          <CreditCard className="w-6 h-6 text-blue-600 mb-3" />
          <h3 className="font-bold text-base">Verified Finance & Operations</h3>
          <p className="text-xs text-slate-600 mt-1">HMAC-SHA256 verified Razorpay sandbox checkout, payroll & payslip PDFs, capacity-checked transport & hostel allocation, and inventory control.</p>
        </div>
      </section>
    </div>
  );
}
