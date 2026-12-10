import React, { useEffect, useState } from "react";
import { AlertTriangle, Plus } from "lucide-react";
import { getData, patchData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function InventoryFeature() {
  const { notify } = useAuth();
  const [items, setItems] = useState<{ id: number; itemCode: string; name: string; category: string; quantity: number; minThreshold: number; unit: string; unitCost: number; location: string }[]>([]);
  const [assets, setAssets] = useState<{ id: number; assetTag: string; name: string; category: string; assignedTo: string; conditionStatus: string }[]>([]);
  const [suppliers, setSuppliers] = useState<{ id: number; name: string; contactPerson: string; phone: string }[]>([]);
  const [pos, setPos] = useState<{ id: number; poNumber: string; supplierId: number; itemId: number; quantity: number; totalCost: number; status: string }[]>([]);
  const [itemForm, setItemForm] = useState({ itemCode: "", name: "", category: "STATIONERY", quantity: "25", minThreshold: "10", unitCost: "100", location: "Central Store" });

  const load = () => {
    getData<typeof items>("/inventory/items").then(setItems).catch(() => {});
    getData<typeof assets>("/inventory/assets").then(setAssets).catch(() => {});
    getData<typeof suppliers>("/inventory/suppliers").then(setSuppliers).catch(() => {});
    getData<typeof pos>("/inventory/purchase-orders").then(setPos).catch(() => {});
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      <Panel title="Add Inventory Item" subtitle="Tracks stock levels with automated low-stock alerts">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            postData("/inventory/items", { ...itemForm, quantity: Number(itemForm.quantity), minThreshold: Number(itemForm.minThreshold), unitCost: Number(itemForm.unitCost) })
              .then(() => { notify("success", "Item added"); setItemForm({ ...itemForm, itemCode: "", name: "" }); load(); })
              .catch((er) => notify("error", er.message));
          }}
          className="grid sm:grid-cols-6 gap-2 text-xs"
        >
          <input required placeholder="Code" value={itemForm.itemCode} onChange={(e) => setItemForm({ ...itemForm, itemCode: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
          <input required placeholder="Item Name" value={itemForm.name} onChange={(e) => setItemForm({ ...itemForm, name: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl" />
          <select value={itemForm.category} onChange={(e) => setItemForm({ ...itemForm, category: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
            <option value="STATIONERY">Stationery</option><option value="LAB_EQUIPMENT">Lab Equipment</option><option value="FURNITURE">Furniture</option><option value="SPORTS">Sports</option><option value="IT_HARDWARE">Computers</option>
          </select>
          <input type="number" min={0} value={itemForm.quantity} onChange={(e) => setItemForm({ ...itemForm, quantity: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
          <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add</button>
        </form>
      </Panel>

      <Panel title="Inventory Stock & Low-Stock Alerts">
        <table className="w-full text-sm">
          <thead><tr className="text-left text-xs uppercase text-slate-500 border-b"><th className="py-2">Code</th><th className="py-2">Name</th><th className="py-2">Category</th><th className="py-2">Stock</th><th className="py-2">Alert</th><th className="py-2 text-right">Adjust</th></tr></thead>
          <tbody className="divide-y">
            {items.map((i) => (
              <tr key={i.id}>
                <td className="py-2.5 font-mono text-xs">{i.itemCode}</td>
                <td className="py-2.5 font-semibold">{i.name}</td>
                <td className="py-2.5 text-xs">{i.category}</td>
                <td className="py-2.5 font-bold">{i.quantity} {i.unit}</td>
                <td className="py-2.5">
                  {i.quantity <= i.minThreshold ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-rose-600"><AlertTriangle className="w-3.5 h-3.5" /> Low Stock (≤{i.minThreshold})</span>
                  ) : <StatusBadge status="AVAILABLE" />}
                </td>
                <td className="py-2.5 text-right space-x-1">
                  <button onClick={() => patchData(`/inventory/items/${i.id}/stock`, { delta: 5 }).then(load)} className="px-2 py-0.5 rounded border text-xs">+5</button>
                  <button onClick={() => patchData(`/inventory/items/${i.id}/stock`, { delta: -1 }).then(load).catch((er) => notify("error", er.message))} className="px-2 py-0.5 rounded border text-xs">-1</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      <div className="grid lg:grid-cols-2 gap-6">
        <Panel title="Tracked School Assets">
          <div className="space-y-2 text-xs">
            {assets.map((a) => (
              <div key={a.id} className="p-2.5 rounded-xl border flex justify-between items-center">
                <div><b className="font-mono">{a.assetTag}</b> — {a.name} <span className="text-slate-500">({a.assignedTo})</span></div>
                <StatusBadge status={a.conditionStatus} />
              </div>
            ))}
          </div>
        </Panel>

        <Panel title="Suppliers & Purchase Orders">
          <div className="space-y-2 text-xs mb-3">
            {suppliers.map((s) => (
              <div key={s.id} className="p-2 rounded-lg bg-slate-50 flex justify-between">
                <b>{s.name}</b><span>{s.contactPerson} • {s.phone}</span>
              </div>
            ))}
          </div>
          <div className="space-y-2 text-xs">
            {pos.map((po) => (
              <div key={po.id} className="p-2 rounded-lg border flex justify-between items-center">
                <span><b>{po.poNumber}</b> • Qty {po.quantity} • INR {po.totalCost}</span>
                {po.status !== "RECEIVED" ? (
                  <button onClick={() => patchData(`/inventory/purchase-orders/${po.id}/receive`).then(load)} className="px-2 py-0.5 rounded bg-emerald-600 text-white">Receive</button>
                ) : <StatusBadge status={po.status} />}
              </div>
            ))}
          </div>
        </Panel>
      </div>
    </div>
  );
}
