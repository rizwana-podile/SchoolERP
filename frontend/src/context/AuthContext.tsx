import React, { createContext, useContext, useEffect, useState } from "react";
import { postData } from "../services/api";
import type { AuthSession, AuthUser } from "../types";

const SESSION_KEY = "scholario_session_v1";

interface ToastItem {
  id: number;
  kind: "success" | "error" | "info";
  text: string;
}

interface AuthContextValue {
  user: AuthUser | null;
  ready: boolean;
  setSession: (session: AuthSession) => void;
  logout: () => void;
  notify: (kind: ToastItem["kind"], text: string) => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [ready, setReady] = useState(false);
  const [toasts, setToasts] = useState<ToastItem[]>([]);

  useEffect(() => {
    const raw = localStorage.getItem(SESSION_KEY);
    if (raw) {
      try {
        const parsed = JSON.parse(raw) as AuthSession;
        if (parsed.user && parsed.accessToken) setUser(parsed.user);
      } catch {
        localStorage.removeItem(SESSION_KEY);
      }
    }
    setReady(true);
  }, []);

  const setSession = (session: AuthSession) => {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    setUser(session.user);
  };

  const logout = () => {
    const raw = localStorage.getItem(SESSION_KEY);
    if (raw) {
      try {
        const parsed = JSON.parse(raw) as AuthSession;
        if (parsed.refreshToken) {
          postData("/auth/logout", { refreshToken: parsed.refreshToken }).catch(() => {});
        }
      } catch {
        // ignore
      }
    }
    localStorage.removeItem(SESSION_KEY);
    setUser(null);
  };

  const notify = (kind: ToastItem["kind"], text: string) => {
    const id = Date.now() + Math.floor(Math.random() * 1000);
    setToasts((prev) => [...prev, { id, kind, text }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 3800);
  };

  return (
    <AuthContext.Provider value={{ user, ready, setSession, logout, notify }}>
      {children}
      <div className="fixed bottom-4 right-4 z-50 space-y-2 max-w-sm">
        {toasts.map((t) => (
          <div
            key={t.id}
            className={`px-4 py-3 rounded-xl shadow-lg border text-sm font-medium ${
              t.kind === "success"
                ? "bg-emerald-50 border-emerald-200 text-emerald-800"
                : t.kind === "error"
                ? "bg-rose-50 border-rose-200 text-rose-800"
                : "bg-blue-50 border-blue-200 text-blue-800"
            }`}
          >
            {t.text}
          </div>
        ))}
      </div>
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
}
