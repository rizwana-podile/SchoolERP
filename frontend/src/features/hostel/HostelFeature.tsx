import React, { useEffect, useState } from "react";
import { Hotel } from "lucide-react";
import { getData, patchData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

export function HostelFeature() {
  const { user, notify } = useAuth();
  const [hostels, setHostels] = useState<{ id: number; name: string; hostelType: string; wardenName: string; status: string }[]>([]);
  const [rooms, setRooms] = useState<{ id: number; hostelId: number; roomNumber: string; capacity: number; occupiedCount: number; monthlyFee: number; status: string }[]>([]);
  const [allocs, setAllocs] = useState<{ id: number; roomId: number; studentId: number; bedNumber: string; status: string }[]>([]);
  const [complaints, setComplaints] = useState<{ id: number; title: string; description: string; status: string }[]>([]);
  const [students, setStudents] = useState<{ id: number; fullName: string }[]>([]);
  const [allocForm, setAllocForm] = useState({ roomId: "2", studentId: "2", bedNumber: "BED-1" });

  const isWarden = ["SUPER_ADMIN", "SCHOOL_ADMIN", "HOSTEL_WARDEN"].includes(user?.role || "");

  const load = () => {
    getData<typeof hostels>("/hostel/buildings").then(setHostels).catch(() => {});
    getData<typeof rooms>("/hostel/rooms").then(setRooms).catch(() => {});
    getData<typeof allocs>("/hostel/allocations").then(setAllocs).catch(() => {});
    getData<typeof complaints>("/hostel/complaints").then(setComplaints).catch(() => {});
    if (isWarden) {
      getData<PagedResponse<{ id: number; fullName: string }>>("/students?size=100").then((r) => setStudents(r.content)).catch(() => {});
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      {isWarden && (
        <Panel title="Allocate Hostel Room" subtitle="Prevents room over-capacity & duplicate active allocations">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              postData("/hostel/allocate", { roomId: Number(allocForm.roomId), studentId: Number(allocForm.studentId), bedNumber: allocForm.bedNumber })
                .then(() => { notify("success", "Room allocated"); load(); })
                .catch((er) => notify("error", er.message));
            }}
            className="grid sm:grid-cols-4 gap-3 text-sm"
          >
            <select value={allocForm.roomId} onChange={(e) => setAllocForm({ ...allocForm, roomId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {rooms.map((r) => <option key={r.id} value={r.id}>Room {r.roomNumber} ({r.occupiedCount}/{r.capacity})</option>)}
            </select>
            <select value={allocForm.studentId} onChange={(e) => setAllocForm({ ...allocForm, studentId: e.target.value })} className="px-3 py-2 border rounded-xl bg-white">
              {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
            </select>
            <input value={allocForm.bedNumber} onChange={(e) => setAllocForm({ ...allocForm, bedNumber: e.target.value })} placeholder="Bed #" className="px-3 py-2 border rounded-xl" />
            <button className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Allocate Room</button>
          </form>
        </Panel>
      )}

      <div className="grid lg:grid-cols-2 gap-6">
        <Panel title="Hostel Buildings & Rooms">
          <div className="space-y-2 mb-4">
            {hostels.map((h) => (
              <div key={h.id} className="p-3 rounded-xl bg-blue-50/70 border border-blue-100 flex justify-between items-center text-xs">
                <div><b className="text-sm flex items-center gap-1.5"><Hotel className="w-4 h-4 text-blue-600" /> {h.name}</b><span className="text-slate-500">Type: {h.hostelType} • Warden: {h.wardenName}</span></div>
                <StatusBadge status={h.status} />
              </div>
            ))}
          </div>
          <table className="w-full text-xs">
            <thead><tr className="text-left text-slate-500 border-b"><th className="py-2">Room</th><th className="py-2">Occupancy</th><th className="py-2">Monthly Fee</th><th className="py-2">Status</th></tr></thead>
            <tbody className="divide-y">
              {rooms.map((r) => (
                <tr key={r.id}><td className="py-2 font-bold">Room {r.roomNumber}</td><td className="py-2">{r.occupiedCount} / {r.capacity}</td><td className="py-2">INR {r.monthlyFee}</td><td className="py-2"><StatusBadge status={r.status} /></td></tr>
              ))}
            </tbody>
          </table>
        </Panel>

        <Panel title="Active Allocations & Complaints">
          <div className="space-y-2 text-xs mb-4">
            {allocs.map((a) => (
              <div key={a.id} className="p-2.5 rounded-xl border flex justify-between items-center">
                <span>Student #{a.studentId} → Room #{a.roomId} ({a.bedNumber})</span>
                <div className="flex items-center gap-2">
                  <StatusBadge status={a.status} />
                  {isWarden && a.status === "ACTIVE" && (
                    <button onClick={() => patchData(`/hostel/allocations/${a.id}/vacate`).then(load)} className="px-2 py-0.5 rounded border">Vacate</button>
                  )}
                </div>
              </div>
            ))}
          </div>
          <div className="space-y-2 text-xs">
            {complaints.map((c) => (
              <div key={c.id} className="p-2.5 rounded-xl bg-slate-50 flex justify-between items-center">
                <div><b>{c.title}</b>: {c.description}</div>
                {isWarden && c.status === "OPEN" && (
                  <button onClick={() => patchData(`/hostel/complaints/${c.id}`, { status: "RESOLVED", resolutionNotes: "Fixed" }).then(load)} className="px-2 py-0.5 rounded bg-emerald-600 text-white">Resolve</button>
                )}
              </div>
            ))}
          </div>
        </Panel>
      </div>
    </div>
  );
}
