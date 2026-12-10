import React, { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  Award, Bell, BookOpen, Building2, Bus, Calendar, CheckSquare, ChevronLeft, ChevronRight,
  ClipboardList, CreditCard, FileBarChart, FileSpreadsheet, GraduationCap, Home, Hotel,
  KeyRound, LayoutDashboard, LogOut, Menu, MessageSquare, Moon, Package, Settings, Shield, Sun,
  Users, UserCheck, Wallet, X,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";
import { getData, patchData, postData } from "../services/api";
import { Modal } from "../components/UiPrimitives";
import { ROLE_LABELS, ROLE_MENUS, ROLE_SLUGS } from "../routes/roleConfig";
import type { RoleCode } from "../types";

function modIcon(m: string) {
  switch (m) {
    case "schools": return Building2;
    case "admissions": return ClipboardList;
    case "visitors": return UserCheck;
    case "students": return GraduationCap;
    case "academics": return Calendar;
    case "attendance": return CheckSquare;
    case "examinations": return Award;
    case "fees": return CreditCard;
    case "homework": return BookOpen;
    case "library": return BookOpen;
    case "transport": return Bus;
    case "hostel": return Hotel;
    case "hr": return Users;
    case "payroll": return Wallet;
    case "inventory": return Package;
    case "events": return Calendar;
    case "communications": return MessageSquare;
    case "certificates": return Award;
    case "reports": return FileBarChart;
    case "users": return Users;
    case "audit": return Shield;
    case "settings": return Settings;
    default: return LayoutDashboard;
  }
}

export function ScholarioLayout({ children }: { children: React.ReactNode }) {
  const { roleSlug = "student", module = "dashboard" } = useParams();
  const navigate = useNavigate();
  const { user, ready, logout, notify } = useAuth();
  const [collapsed, setCollapsed] = useState(false);
  const [mobile, setMobile] = useState(false);
  const [dark, setDark] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [pwdOpen, setPwdOpen] = useState(false);
  const [pwdForm, setPwdForm] = useState({ currentPassword: "", newPassword: "" });
  const [notifs, setNotifs] = useState<{ id: number; title: string; message: string; deliveryStatus: string; read: boolean }[]>([]);

  useEffect(() => {
    const saved = localStorage.getItem("scholario_theme") === "dark";
    setDark(saved);
    document.documentElement.classList.toggle("dark", saved);
  }, []);

  useEffect(() => {
    if (!ready) return;
    if (!user) {
      navigate("/login", { replace: true });
      return;
    }
    const own = ROLE_SLUGS[user.role as RoleCode];
    if (own && own !== roleSlug) {
      navigate(`/${own}/dashboard`, { replace: true });
    }
  }, [ready, user, roleSlug, navigate]);

  const loadNotifs = () => {
    if (!user) return;
    getData<typeof notifs>("/notifications").then(setNotifs).catch(() => {});
  };

  useEffect(() => {
    loadNotifs();
  }, [user, module]);

  if (!ready || !user) {
    return (
      <div className="min-h-screen flex items-center justify-center text-sm text-slate-500">
        Loading SCHOLARIO Enterprise ERP...
      </div>
    );
  }

  const nav = ROLE_MENUS[user.role] || [];
  const title = nav.find((n) => n.module === module)?.label || "Dashboard";
  const unreadCount = notifs.filter((n) => !n.read).length;

  const toggleDark = () => {
    const next = !dark;
    setDark(next);
    document.documentElement.classList.toggle("dark", next);
    localStorage.setItem("scholario_theme", next ? "dark" : "light");
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 flex">
      {mobile && <div className="fixed inset-0 z-30 bg-slate-900/40 lg:hidden" onClick={() => setMobile(false)} />}

      <aside
        className={`fixed lg:sticky top-0 left-0 z-40 h-screen bg-white dark:bg-slate-900 border-r border-slate-200 dark:border-slate-800 flex flex-col transition-all duration-200 ${
          collapsed ? "w-20" : "w-64"
        } ${mobile ? "translate-x-0" : "-translate-x-full lg:translate-x-0"}`}
      >
        <div className="h-16 px-4 flex items-center justify-between border-b border-slate-100 dark:border-slate-800">
          <Link to={`/${roleSlug}/dashboard`} className="flex items-center gap-2.5 overflow-hidden">
            <div className="w-9 h-9 rounded-xl bg-blue-600 text-white flex items-center justify-center font-bold shrink-0 shadow-sm">
              SC
            </div>
            {!collapsed && (
              <div>
                <div className="font-bold text-sm text-slate-900 dark:text-white tracking-tight">SCHOLARIO</div>
                <div className="text-[11px] text-blue-600 dark:text-blue-400 font-medium">Enterprise School ERP</div>
              </div>
            )}
          </Link>
          <button
            onClick={() => setCollapsed((v) => !v)}
            className="hidden lg:inline-flex p-1.5 rounded-lg text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800"
            title="Toggle Sidebar"
          >
            {collapsed ? <ChevronRight className="w-4 h-4" /> : <ChevronLeft className="w-4 h-4" />}
          </button>
          <button onClick={() => setMobile(false)} className="lg:hidden p-1.5">
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="px-3 py-3 border-b border-slate-100 dark:border-slate-800">
          <div className="px-3 py-2 rounded-xl bg-blue-50 dark:bg-slate-800/80 border border-blue-100 dark:border-slate-700">
            <div className="text-[10px] uppercase tracking-wider text-blue-700 dark:text-blue-300 font-bold">
              {collapsed ? ROLE_LABELS[user.role].slice(0, 3) : ROLE_LABELS[user.role]}
            </div>
            {!collapsed && (
              <>
                <div className="text-xs font-semibold truncate mt-0.5">{user.fullName}</div>
                <div className="text-[11px] text-slate-500 dark:text-slate-400 truncate">{user.schoolName}</div>
              </>
            )}
          </div>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-3 space-y-1">
          {nav.map((item) => {
            const Icon = modIcon(item.module);
            const active = module === item.module;
            return (
              <Link
                key={item.module}
                to={`/${roleSlug}/${item.module}`}
                onClick={() => setMobile(false)}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                  active
                    ? "bg-blue-600 text-white shadow-sm"
                    : "text-slate-600 dark:text-slate-300 hover:bg-blue-50 dark:hover:bg-slate-800 hover:text-blue-700"
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                {!collapsed && <span className="truncate">{item.label}</span>}
              </Link>
            );
          })}
        </nav>

        <div className="p-3 border-t border-slate-100 dark:border-slate-800 space-y-1">
          <Link
            to="/"
            className="w-full flex items-center gap-3 px-3 py-2 rounded-xl text-xs font-medium text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <Home className="w-4 h-4 shrink-0" />
            {!collapsed && <span>Public Portal</span>}
          </Link>
          <button
            onClick={() => {
              logout();
              navigate("/login");
            }}
            className="w-full flex items-center gap-3 px-3 py-2 rounded-xl text-sm font-medium text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/40"
          >
            <LogOut className="w-4 h-4 shrink-0" />
            {!collapsed && <span>Sign Out</span>}
          </button>
        </div>
      </aside>

      <div className="flex-1 min-w-0 flex flex-col">
        <header className="sticky top-0 z-20 h-16 bg-white/95 dark:bg-slate-900/95 backdrop-blur border-b border-slate-200 dark:border-slate-800 px-4 lg:px-6 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <button onClick={() => setMobile(true)} className="lg:hidden p-2 rounded-xl border border-slate-200">
              <Menu className="w-4 h-4" />
            </button>
            <div>
              <h1 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">{title}</h1>
              <p className="text-xs text-slate-500 hidden sm:block">
                {user.schoolName} • {ROLE_LABELS[user.role]}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {["SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "ACCOUNTANT"].includes(user.role) && (
              <Link
                to={`/${roleSlug}/reports`}
                className="hidden sm:inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl border border-slate-200 dark:border-slate-700 text-xs font-medium hover:bg-blue-50"
              >
                <FileSpreadsheet className="w-3.5 h-3.5 text-blue-600" /> Exports
              </Link>
            )}
            <button
              onClick={() => setPwdOpen(true)}
              className="hidden sm:inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl border border-slate-200 dark:border-slate-700 text-xs font-medium hover:bg-slate-50 dark:hover:bg-slate-800"
              title="Change Password"
            >
              <KeyRound className="w-3.5 h-3.5 text-blue-600" /> Security
            </button>
            <button
              onClick={toggleDark}
              className="p-2 rounded-xl border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800"
              title="Toggle Theme"
            >
              {dark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>
            <div className="relative">
              <button
                onClick={() => setNotifOpen((v) => !v)}
                className="relative p-2 rounded-xl border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800"
              >
                <Bell className="w-4 h-4" />
                {unreadCount > 0 && (
                  <span className="absolute -top-1 -right-1 px-1.5 min-w-[18px] h-[18px] rounded-full bg-blue-600 text-white text-[10px] font-bold flex items-center justify-center">
                    {unreadCount}
                  </span>
                )}
              </button>
              {notifOpen && (
                <div className="absolute right-0 mt-2 w-80 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl shadow-xl p-3 z-50">
                  <div className="flex justify-between pb-2 mb-2 border-b text-xs font-bold uppercase text-slate-500">
                    <span>Notifications ({notifs.length})</span>
                    <button onClick={() => setNotifOpen(false)} className="text-blue-600">Close</button>
                  </div>
                  <div className="max-h-64 overflow-y-auto space-y-2 text-xs">
                    {notifs.map((n) => (
                      <div
                        key={n.id}
                        onClick={() => patchData(`/notifications/${n.id}/read`).then(loadNotifs).catch(() => {})}
                        className={`p-2.5 rounded-xl cursor-pointer border ${
                          n.read ? "bg-slate-50 dark:bg-slate-800 border-transparent" : "bg-blue-50/70 border-blue-200"
                        }`}
                      >
                        <div className="font-semibold text-slate-900 dark:text-white">{n.title}</div>
                        <div className="text-slate-600 dark:text-slate-300 mt-0.5">{n.message}</div>
                        <div className="text-[10px] text-slate-400 mt-1">Delivery: {n.deliveryStatus}</div>
                      </div>
                    ))}
                    {notifs.length === 0 && <p className="text-center text-slate-500 py-4">No notifications.</p>}
                  </div>
                </div>
              )}
            </div>
          </div>
        </header>
        <main className="flex-1 p-4 lg:p-6 max-w-[1600px] w-full mx-auto">{children}</main>
      </div>
      <Modal open={pwdOpen} title="Account Security — Change Password" onClose={() => setPwdOpen(false)}>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/auth/change-password", pwdForm)
              .then(() => {
                notify("success", "Password updated successfully");
                setPwdForm({ currentPassword: "", newPassword: "" });
                setPwdOpen(false);
              })
              .catch((er) => notify("error", er.message));
          }}
          className="space-y-3 text-sm"
        >
          <input required type="password" placeholder="Current Password" value={pwdForm.currentPassword} onChange={(e) => setPwdForm({ ...pwdForm, currentPassword: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
          <input required minLength={6} type="password" placeholder="New Password (min 6 characters)" value={pwdForm.newPassword} onChange={(e) => setPwdForm({ ...pwdForm, newPassword: e.target.value })} className="w-full px-3 py-2 border rounded-xl" />
          <button className="w-full py-2.5 rounded-xl bg-blue-600 text-white font-semibold">Update Password</button>
        </form>
      </Modal>
    </div>
  );
}
