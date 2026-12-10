import React, { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useForm } from "react-hook-form";
import { ArrowRight, GraduationCap, KeyRound, Lock, Mail, UserPlus } from "lucide-react";
import { postData } from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import { DEMO_ACCOUNTS, ROLE_SLUGS } from "../../routes/roleConfig";
import type { AuthSession } from "../../types";

const SHOW_DEMO = import.meta.env.DEV || import.meta.env.VITE_SHOW_DEMO_ACCOUNTS === "true";
const DEV_DEMO_CRED = import.meta.env.VITE_DEMO_PASSWORD || "";

export function LoginPage() {
  const navigate = useNavigate();
  const { setSession, notify } = useAuth();
  const [busy, setBusy] = useState(false);
  const { register, handleSubmit, setValue, setFocus } = useForm({
    defaultValues: { email: "schooladmin@scholario.demo", password: DEV_DEMO_CRED },
  });

  const doLogin = async (vals: { email: string; password: string }) => {
    setBusy(true);
    try {
      const res = await postData<AuthSession>("/auth/login", vals);
      setSession(res);
      notify("success", `Welcome ${res.user.fullName}`);
      navigate(`/${ROLE_SLUGS[res.user.role]}/dashboard`);
    } catch (e) {
      notify("error", e instanceof Error ? e.message : "Login failed");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="min-h-screen bg-blue-50/50 flex items-center justify-center p-4 lg:p-8">
      <div className="max-w-5xl w-full grid lg:grid-cols-12 bg-white rounded-2xl shadow-xl border border-blue-100 overflow-hidden">
        <div className="lg:col-span-5 p-6 sm:p-8 flex flex-col justify-between">
          <div>
            <Link to="/" className="flex items-center gap-2.5 mb-8">
              <div className="w-10 h-10 rounded-xl bg-blue-600 text-white flex items-center justify-center">
                <GraduationCap className="w-5 h-5" />
              </div>
              <div>
                <div className="font-bold text-lg text-slate-900 leading-tight">SCHOLARIO</div>
                <div className="text-xs text-blue-600 font-medium">Enterprise School ERP</div>
              </div>
            </Link>
            <h1 className="text-2xl font-bold text-slate-900">Sign In</h1>
            <p className="text-sm text-slate-600 mt-1">Role-based portal for all 12 school departments.</p>

            <form onSubmit={handleSubmit(doLogin)} className="mt-6 space-y-4">
              <div>
                <label className="text-xs font-semibold text-slate-700">Email</label>
                <div className="relative mt-1">
                  <Mail className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                  <input type="email" {...register("email", { required: true })} className="w-full pl-9 pr-3 py-2 text-sm border rounded-xl outline-none focus:ring-2 focus:ring-blue-500" />
                </div>
              </div>
              <div>
                <div className="flex justify-between">
                  <label className="text-xs font-semibold text-slate-700">Password</label>
                  <Link to="/forgot-password" className="text-xs text-blue-600 hover:underline">Forgot?</Link>
                </div>
                <div className="relative mt-1">
                  <Lock className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                  <input type="password" {...register("password", { required: true })} className="w-full pl-9 pr-3 py-2 text-sm border rounded-xl outline-none focus:ring-2 focus:ring-blue-500" />
                </div>
              </div>
              <button disabled={busy} className="w-full py-2.5 rounded-xl bg-blue-600 hover:bg-blue-700 text-white font-semibold text-sm flex items-center justify-center gap-2">
                {busy ? "Signing In..." : "Sign In"} <ArrowRight className="w-4 h-4" />
              </button>
            </form>
          </div>
          <div className="mt-6 pt-4 border-t text-xs text-slate-500 flex justify-between">
            <span>New Parent / Guardian?</span>
            <Link to="/register" className="font-semibold text-blue-600 hover:underline">Create Account →</Link>
          </div>
        </div>

        <div className="lg:col-span-7 bg-slate-50 border-l border-slate-100 p-6 sm:p-8 flex flex-col justify-between">
          {SHOW_DEMO ? (
            <>
              <div>
                <div className="flex justify-between items-center mb-3">
                  <span className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-blue-700">
                    <KeyRound className="w-4 h-4" /> 12-Role Demo Directory (Dev)
                  </span>
                  <span className="text-[11px] font-mono px-2.5 py-0.5 rounded-full bg-blue-100 text-blue-800">
                    {DEV_DEMO_CRED ? "Env Quick-Login Active" : "Click role to prefill email"}
                  </span>
                </div>
                <div className="grid sm:grid-cols-2 gap-2">
                  {DEMO_ACCOUNTS.map((a) => (
                    <button
                      key={a.role}
                      type="button"
                      onClick={() => {
                        setValue("email", a.email);
                        if (DEV_DEMO_CRED) {
                          setValue("password", DEV_DEMO_CRED);
                          doLogin({ email: a.email, password: DEV_DEMO_CRED });
                        } else {
                          setFocus("password");
                        }
                      }}
                      className="text-left p-2.5 rounded-xl bg-white hover:bg-blue-50 border border-slate-200 hover:border-blue-300 transition-colors shadow-2xs"
                    >
                      <div className="text-xs font-bold text-slate-800">{a.label}</div>
                      <div className="text-[10px] font-mono text-slate-500 truncate">{a.email}</div>
                    </button>
                  ))}
                </div>
              </div>
              <div className="text-[11px] text-slate-500 mt-4">
                Demo Notice: Seeded school records, Razorpay sandbox orders, and transport demo coordinates are for local verification.
              </div>
            </>
          ) : (
            <div className="my-auto space-y-2">
              <h2 className="text-xl font-bold text-slate-900">SCHOLARIO Institutional Portal</h2>
              <p className="text-sm text-slate-600">Sign in with your school-issued credentials to access your role workspace.</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export function RegisterPage() {
  const navigate = useNavigate();
  const { setSession, notify } = useAuth();
  const [form, setForm] = useState({ fullName: "", email: "", phone: "", password: "" });

  return (
    <div className="min-h-screen bg-blue-50/50 flex items-center justify-center p-4">
      <div className="max-w-md w-full bg-white rounded-2xl border border-blue-100 shadow-lg p-7 space-y-4">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-xl bg-blue-600 text-white flex items-center justify-center"><UserPlus className="w-4 h-4" /></div>
          <div>
            <h1 className="font-bold text-lg">Parent Registration</h1>
            <p className="text-xs text-slate-500">Create your SCHOLARIO guardian account</p>
          </div>
        </div>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData<AuthSession>("/auth/register", form)
              .then((r) => {
                setSession(r);
                notify("success", "Registered successfully");
                navigate("/parent/dashboard");
              })
              .catch((er) => notify("error", er.message));
          }}
          className="space-y-3"
        >
          <input required placeholder="Full Name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-xl" />
          <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-xl" />
          <input required placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-xl" />
          <input required type="password" minLength={6} placeholder="Password (min 6)" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-xl" />
          <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white text-sm font-semibold">Register & Continue</button>
        </form>
        <div className="text-center text-xs"><Link to="/login" className="text-blue-600 hover:underline">Back to Sign In</Link></div>
      </div>
    </div>
  );
}

export function RecoveryPage({ mode }: { mode: "forgot" | "reset" }) {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const { notify } = useAuth();
  const [email, setEmail] = useState(params.get("email") || "");
  const [token, setToken] = useState(params.get("token") || "");
  const [newPassword, setNewPassword] = useState("");
  const [hint, setHint] = useState<string | null>(null);

  return (
    <div className="min-h-screen bg-blue-50/50 flex items-center justify-center p-4">
      <div className="max-w-md w-full bg-white rounded-2xl border border-blue-100 shadow-lg p-7 space-y-4">
        <h1 className="font-bold text-lg">{mode === "forgot" ? "Forgot Password" : "Reset Password"}</h1>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (mode === "forgot") {
              postData<{ devResetToken: string }>("/auth/forgot-password", { email })
                .then((r) => setHint(r.devResetToken))
                .catch((er) => notify("error", er.message));
            } else {
              postData("/auth/reset-password", { email, token, newPassword })
                .then(() => {
                  notify("success", "Password updated");
                  navigate("/login");
                })
                .catch((er) => notify("error", er.message));
            }
          }}
          className="space-y-3"
        >
          <input required type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-xl" />
          {mode === "reset" && (
            <>
              <input required placeholder="Reset Token" value={token} onChange={(e) => setToken(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-xl font-mono" />
              <input required type="password" minLength={6} placeholder="New Password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-xl" />
            </>
          )}
          <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white text-sm font-semibold">
            {mode === "forgot" ? "Request Reset Token" : "Confirm Reset"}
          </button>
        </form>
        {hint && (
          <div className="p-3 rounded-xl bg-blue-50 text-xs">
            Dev Token: <b>{hint}</b> —{" "}
            <Link to={`/reset-password?email=${encodeURIComponent(email)}&token=${encodeURIComponent(hint)}`} className="underline text-blue-700">
              Reset now →
            </Link>
          </div>
        )}
        <div className="text-center text-xs"><Link to="/login" className="text-blue-600 hover:underline">Back to Sign In</Link></div>
      </div>
    </div>
  );
}
