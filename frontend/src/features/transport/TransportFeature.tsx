import React, { useEffect, useState } from "react";
import { Bus, MapPin } from "lucide-react";
import { getData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

export function TransportFeature() {
  const { user, notify } = useAuth();
  const [routes, setRoutes] = useState<{ id: number; routeCode: string; routeName: string; vehicleId: number; driverId: number; monthlyFee: number; scheduleSummary: string; status: string }[]>([]);
  const [allocs, setAllocs] = useState<{ id: number; studentId: number; routeId: number; stopId: number; status: string }[]>([]);
  const [telemetry, setTelemetry] = useState<{ demoMode: boolean; notice: string; vehicles: { id: number; vehicleNumber: string; capacity: number; gpsDemoLat: number; gpsDemoLng: number; status: string }[] } | null>(null);
  const [students, setStudents] = useState<{ id: number; fullName: string }[]>([]);
  const [allocForm, setAllocForm] = useState({ studentId: "2", routeId: "1", stopId: "1" });

  const isMgr = ["SUPER_ADMIN", "SCHOOL_ADMIN", "TRANSPORT_MANAGER"].includes(user?.role || "");

  const load = () => {
    getData<typeof routes>("/transport/routes").then(setRoutes).catch(() => {});
    getData<typeof allocs>("/transport/allocations").then(setAllocs).catch(() => {});
    getData<NonNullable<typeof telemetry>>("/transport/telemetry").then(setTelemetry).catch(() => {});
    if (isMgr) {
      getData<PagedResponse<{ id: number; fullName: string }>>("/students?size=100").then((r) => setStudents(r.content)).catch(() => {});
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      {telemetry && (
        <div className="p-3.5 rounded-2xl bg-amber-50 border border-amber-200 text-amber-800 text-xs flex items-center gap-2">
          <MapPin className="w-4 h-4 shrink-0" />
          <span><b>{telemetry.demoMode ? "GPS Demo Mode:" : "Live GPS:"}</b> {telemetry.notice}</span>
        </div>
      )}

      {isMgr && (
        <Panel title="Allocate Student to Transport Route" subtitle="Enforces vehicle seating capacity">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/transport/allocate", { studentId: Number(allocForm.studentId), routeId: Number(allocForm.routeId), stopId: Number(allocForm.stopId) })
                .then(() => { notify("success", "Transport allocated"); load(); })
                .catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-4 gap-3 text-sm"
          >
            <select value={allocForm.studentId} onChange={(e) => setAllocForm({ ...allocForm, studentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
            </select>
            <select value={allocForm.routeId} onChange={(e) => setAllocForm({ ...allocForm, routeId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {routes.map((r) => <option key={r.id} value={r.id}>{r.routeCode} — {r.routeName}</option>)}
            </select>
            <input type="number" min={1} value={allocForm.stopId} onChange={(e) => setAllocForm({ ...allocForm, stopId: e.target.value })} placeholder="Stop ID" className="px-3 py-2 border rounded-xl" />
            <button className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Allocate Route</button>
          </form>
        </Panel>
      )}

      <div className="grid lg:grid-cols-2 gap-6">
        <Panel title="Active Routes & Schedules">
          <div className="space-y-2.5">
            {routes.map((r) => (
              <div key={r.id} className="p-3 rounded-xl border flex justify-between items-center text-xs">
                <div>
                  <div className="font-bold text-sm flex items-center gap-1.5"><Bus className="w-4 h-4 text-blue-600" /> {r.routeCode} — {r.routeName}</div>
                  <div className="text-slate-500 mt-0.5">{r.scheduleSummary} • Monthly Fee: INR {r.monthlyFee}</div>
                </div>
                <StatusBadge status={r.status} />
              </div>
            ))}
          </div>
        </Panel>

        <Panel title="Fleet Vehicles & Telemetry Coordinates">
          <div className="space-y-2.5">
            {(telemetry?.vehicles || []).map((v) => (
              <div key={v.id} className="p-3 rounded-xl border flex justify-between items-center text-xs">
                <div>
                  <div className="font-bold text-sm">{v.vehicleNumber} (Cap: {v.capacity})</div>
                  <div className="text-slate-500 font-mono">Demo Coords: {v.gpsDemoLat}, {v.gpsDemoLng}</div>
                </div>
                <StatusBadge status={v.status} />
              </div>
            ))}
          </div>
        </Panel>
      </div>

      <Panel title="Student Transport Allocations">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Student #</th><th className="py-2">Route #</th><th className="py-2">Stop #</th><th className="py-2">Status</th></tr>
          </thead>
          <tbody className="divide-y">
            {allocs.map((a) => (
              <tr key={a.id}><td className="py-2 text-xs">#{a.studentId}</td><td className="py-2 text-xs">Route #{a.routeId}</td><td className="py-2 text-xs">Stop #{a.stopId}</td><td className="py-2"><StatusBadge status={a.status} /></td></tr>
            ))}
          </tbody>
        </table>
      </Panel>
    </div>
  );
}
