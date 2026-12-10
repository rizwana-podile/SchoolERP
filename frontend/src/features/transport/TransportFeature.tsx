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
  const [vehForm, setVehForm] = useState({ vehicleNumber: "", vehicleType: "BUS", capacity: "40" });
  const [drvForm, setDrvForm] = useState({ fullName: "", phone: "", licenseNumber: "" });
  const [routeForm, setRouteForm] = useState({ routeCode: "", routeName: "", vehicleId: "1", driverId: "1", monthlyFee: "1500", scheduleSummary: "07:30 AM - 04:00 PM" });
  const [stopForm, setStopForm] = useState({ routeId: "1", stopName: "", stopOrder: "1", pickupTime: "07:45", dropTime: "15:45" });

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
        <div className="space-y-6">
          <div className="grid lg:grid-cols-2 gap-6">
            <Panel title="Register Vehicle & Driver">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/transport/vehicles", { ...vehForm, capacity: Number(vehForm.capacity) })
                    .then(() => { notify("success", "Vehicle registered"); setVehForm({ ...vehForm, vehicleNumber: "" }); load(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="grid grid-cols-4 gap-2 text-xs mb-3"
              >
                <input required placeholder="Bus # (KA-01-S-101)" value={vehForm.vehicleNumber} onChange={(e) => setVehForm({ ...vehForm, vehicleNumber: e.target.value })} className="col-span-2 px-2.5 py-2 border rounded-xl" />
                <input type="number" min={5} value={vehForm.capacity} onChange={(e) => setVehForm({ ...vehForm, capacity: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Add Bus</button>
              </form>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/transport/drivers", drvForm)
                    .then(() => { notify("success", "Driver added"); setDrvForm({ fullName: "", phone: "", licenseNumber: "" }); load(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="grid grid-cols-4 gap-2 text-xs"
              >
                <input required placeholder="Driver Name" value={drvForm.fullName} onChange={(e) => setDrvForm({ ...drvForm, fullName: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input required placeholder="Phone" value={drvForm.phone} onChange={(e) => setDrvForm({ ...drvForm, phone: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input required placeholder="License #" value={drvForm.licenseNumber} onChange={(e) => setDrvForm({ ...drvForm, licenseNumber: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <button className="py-2 rounded-xl border font-semibold">Add Driver</button>
              </form>
            </Panel>

            <Panel title="Create Route & Stops">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/transport/routes", { ...routeForm, vehicleId: Number(routeForm.vehicleId), driverId: Number(routeForm.driverId), monthlyFee: Number(routeForm.monthlyFee) })
                    .then(() => { notify("success", "Route created"); setRouteForm({ ...routeForm, routeCode: "", routeName: "" }); load(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="grid grid-cols-4 gap-2 text-xs mb-3"
              >
                <input required placeholder="Code (RT-05)" value={routeForm.routeCode} onChange={(e) => setRouteForm({ ...routeForm, routeCode: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input required placeholder="Route Name" value={routeForm.routeName} onChange={(e) => setRouteForm({ ...routeForm, routeName: e.target.value })} className="col-span-2 px-2.5 py-2 border rounded-xl" />
                <input type="number" min={0} placeholder="Fee" value={routeForm.monthlyFee} onChange={(e) => setRouteForm({ ...routeForm, monthlyFee: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input placeholder="Vehicle ID" type="number" value={routeForm.vehicleId} onChange={(e) => setRouteForm({ ...routeForm, vehicleId: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input placeholder="Driver ID" type="number" value={routeForm.driverId} onChange={(e) => setRouteForm({ ...routeForm, driverId: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <input placeholder="Schedule" value={routeForm.scheduleSummary} onChange={(e) => setRouteForm({ ...routeForm, scheduleSummary: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
                <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Add Route</button>
              </form>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  postData("/transport/stops", { ...stopForm, routeId: Number(stopForm.routeId), stopOrder: Number(stopForm.stopOrder) })
                    .then(() => { notify("success", "Stop added"); setStopForm({ ...stopForm, stopName: "" }); load(); })
                    .catch((er) => notify("error", er.message));
                }}
                className="grid grid-cols-4 gap-2 text-xs"
              >
                <select value={stopForm.routeId} onChange={(e) => setStopForm({ ...stopForm, routeId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                  {routes.map((r) => <option key={r.id} value={r.id}>{r.routeCode}</option>)}
                </select>
                <input required placeholder="Stop Name" value={stopForm.stopName} onChange={(e) => setStopForm({ ...stopForm, stopName: e.target.value })} className="col-span-2 px-2.5 py-2 border rounded-xl" />
                <button className="py-2 rounded-xl border font-semibold">Add Stop</button>
              </form>
            </Panel>
          </div>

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
        </div>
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
