import React, { useEffect, useState } from "react";
import { CreditCard, Download, Plus, ShieldCheck } from "lucide-react";
import { downloadBinary, getData, patchData, postData } from "../../services/api";
import { EmptyState, Modal, Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";
import type { PagedResponse } from "../../types";

interface Invoice {
  id: number;
  studentId: number;
  invoiceNumber: string;
  title: string;
  installmentLabel: string;
  dueDate: string;
  totalAmount: number;
  discountAmount: number;
  paidAmount: number;
  balanceAmount: number;
  status: string;
}

interface Payment {
  id: number;
  invoiceId: number;
  receiptNumber: string;
  amount: number;
  paymentMethod: string;
  status: string;
  paidAt: string;
}

export function FeesFinanceFeature() {
  const { user, notify } = useAuth();
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [categories, setCategories] = useState<{ id: number; code: string; name: string }[]>([]);
  const [structures, setStructures] = useState<{ id: number; classRoomId: number; feeCategoryId: number; amount: number; frequency: string }[]>([]);
  const [discounts, setDiscounts] = useState<{ id: number; name: string; discountType: string; discountValue: number }[]>([]);
  const [scholarships, setScholarships] = useState<{ id: number; name: string; criteria: string; amount: number }[]>([]);
  const [refunds, setRefunds] = useState<{ id: number; paymentId: number; amount: number; reason: string; status: string }[]>([]);
  const [expenses, setExpenses] = useState<{ id: number; category: string; description: string; amount: number; expenseDate: string }[]>([]);
  const [students, setStudents] = useState<{ id: number; fullName: string }[]>([]);
  const [classes, setClasses] = useState<{ id: number; name: string }[]>([]);
  const [genForm, setGenForm] = useState({ studentId: "1", title: "Term Fee Invoice", installmentLabel: "TERM-3", discountAmount: "0" });
  const [expForm, setExpForm] = useState({ category: "UTILITIES", description: "", amount: "", expenseDate: new Date().toISOString().slice(0, 10) });
  const [structForm, setStructForm] = useState({ classRoomId: "2", feeCategoryId: "1", amount: "5000", frequency: "TERM" });
  const [checkoutTarget, setCheckoutTarget] = useState<Invoice | null>(null);
  const [payAmount, setPayAmount] = useState("");
  const [orderInfo, setOrderInfo] = useState<{
    paymentId: number;
    gatewayOrderId: string;
    sandboxMode: boolean;
    sandboxSuggestedPaymentId?: string;
    sandboxTestSignature?: string;
  } | null>(null);

  const isFinance = ["SUPER_ADMIN", "SCHOOL_ADMIN", "ACCOUNTANT"].includes(user?.role || "");

  const load = () => {
    getData<Invoice[]>("/fees/invoices").then(setInvoices).catch(() => {});
    getData<Payment[]>("/fees/payments").then(setPayments).catch(() => {});
    if (isFinance) {
      getData<typeof categories>("/fees/categories").then(setCategories).catch(() => {});
      getData<typeof structures>("/fees/structures").then(setStructures).catch(() => {});
      getData<typeof discounts>("/fees/discounts").then(setDiscounts).catch(() => {});
      getData<typeof scholarships>("/fees/scholarships").then(setScholarships).catch(() => {});
      getData<typeof refunds>("/fees/refunds").then(setRefunds).catch(() => {});
      getData<typeof expenses>("/fees/expenses").then(setExpenses).catch(() => {});
      getData<typeof classes>("/academics/classes").then(setClasses).catch(() => {});
      getData<PagedResponse<{ id: number; fullName: string }>>("/students?size=100").then((r) => setStudents(r.content)).catch(() => {});
    }
  };

  useEffect(() => { load(); }, []);

  const initiateRazorpayOrder = async () => {
    if (!checkoutTarget) return;
    try {
      const ord = await postData<NonNullable<typeof orderInfo>>("/fees/payments/create-order", {
        invoiceId: checkoutTarget.id,
        amount: Number(payAmount || checkoutTarget.balanceAmount),
      });
      setOrderInfo(ord);
    } catch (er) {
      notify("error", er instanceof Error ? er.message : "Failed to create order");
    }
  };

  const verifyOrder = async () => {
    if (!orderInfo) return;
    try {
      await postData("/fees/payments/verify", {
        paymentId: orderInfo.paymentId,
        gatewayOrderId: orderInfo.gatewayOrderId,
        gatewayPaymentId: orderInfo.sandboxSuggestedPaymentId || `pay_${Date.now()}`,
        gatewaySignature: orderInfo.sandboxTestSignature || "",
      });
      notify("success", "Payment signature verified & invoice settled!");
      setCheckoutTarget(null);
      setOrderInfo(null);
      load();
    } catch (er) {
      notify("error", er instanceof Error ? er.message : "Verification failed");
    }
  };

  return (
    <div className="space-y-6">
      {isFinance && (
        <div className="grid lg:grid-cols-2 gap-6">
          <Panel title="Generate Student Fee Invoice" subtitle="Calculates fee structure & optional concession">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/fees/invoices/generate", {
                  studentId: Number(genForm.studentId),
                  title: genForm.title,
                  installmentLabel: genForm.installmentLabel,
                  discountAmount: Number(genForm.discountAmount || 0),
                }).then(() => { notify("success", "Invoice generated"); load(); }).catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-4 gap-2 text-xs"
            >
              <select value={genForm.studentId} onChange={(e) => setGenForm({ ...genForm, studentId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {students.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
              </select>
              <input required value={genForm.title} onChange={(e) => setGenForm({ ...genForm, title: e.target.value })} placeholder="Invoice Title" className="px-2.5 py-2 border rounded-xl" />
              <input type="number" min={0} value={genForm.discountAmount} onChange={(e) => setGenForm({ ...genForm, discountAmount: e.target.value })} placeholder="Discount" className="px-2.5 py-2 border rounded-xl" />
              <button className="px-3 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1">
                <Plus className="w-3.5 h-3.5" /> Generate
              </button>
            </form>
          </Panel>

          <Panel title="Configure Class Fee Structure">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/fees/structures", {
                  classRoomId: Number(structForm.classRoomId),
                  feeCategoryId: Number(structForm.feeCategoryId),
                  amount: Number(structForm.amount),
                  frequency: structForm.frequency,
                }).then(() => { notify("success", "Fee structure saved"); load(); }).catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-4 gap-2 text-xs"
            >
              <select value={structForm.classRoomId} onChange={(e) => setStructForm({ ...structForm, classRoomId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <select value={structForm.feeCategoryId} onChange={(e) => setStructForm({ ...structForm, feeCategoryId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                {categories.map((fc) => <option key={fc.id} value={fc.id}>{fc.name}</option>)}
              </select>
              <input type="number" min={1} value={structForm.amount} onChange={(e) => setStructForm({ ...structForm, amount: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Add Rule</button>
            </form>
          </Panel>
        </div>
      )}

      <Panel title="Fee Invoices" subtitle="Pay online via Razorpay Test/Sandbox HMAC Verification or record offline counter collection">
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs uppercase text-slate-500 border-b">
                <th className="py-2">Invoice #</th><th className="py-2">Title</th><th className="py-2">Due Date</th><th className="py-2">Total</th><th className="py-2">Paid</th><th className="py-2">Balance</th><th className="py-2">Status</th><th className="py-2 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {invoices.map((inv) => (
                <tr key={inv.id}>
                  <td className="py-2.5 font-mono text-xs font-semibold">{inv.invoiceNumber}</td>
                  <td className="py-2.5 font-medium">{inv.title}</td>
                  <td className="py-2.5 text-xs">{inv.dueDate}</td>
                  <td className="py-2.5 text-xs">INR {inv.totalAmount.toLocaleString()}</td>
                  <td className="py-2.5 text-xs text-emerald-700">INR {inv.paidAmount.toLocaleString()}</td>
                  <td className="py-2.5 font-bold">INR {inv.balanceAmount.toLocaleString()}</td>
                  <td className="py-2.5"><StatusBadge status={inv.status} /></td>
                  <td className="py-2.5 text-right space-x-1.5 whitespace-nowrap">
                    {inv.balanceAmount > 0 && (
                      <>
                        <button
                          onClick={() => { setCheckoutTarget(inv); setPayAmount(String(inv.balanceAmount)); setOrderInfo(null); }}
                          className="px-2.5 py-1 rounded-lg bg-blue-600 text-white text-xs font-medium inline-flex items-center gap-1"
                        >
                          <CreditCard className="w-3.5 h-3.5" /> Pay Online
                        </button>
                        {isFinance && (
                          <button
                            onClick={() =>
                              postData("/fees/payments/offline", { invoiceId: inv.id, amount: inv.balanceAmount, paymentMethod: "CASH", remarks: "Cash Counter" })
                                .then(() => { notify("success", "Cash payment recorded"); load(); })
                                .catch((er) => notify("error", er.message))
                            }
                            className="px-2.5 py-1 rounded-lg border text-xs"
                          >
                            Mark Cash Paid
                          </button>
                        )}
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {invoices.length === 0 && <EmptyState message="No fee invoices found." />}
        </div>
      </Panel>

      <Panel title="Payment History & Official Receipts">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Receipt #</th><th className="py-2">Amount</th><th className="py-2">Method</th><th className="py-2">Status</th><th className="py-2 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {payments.map((p) => (
              <tr key={p.id}>
                <td className="py-2.5 font-mono text-xs font-semibold">{p.receiptNumber}</td>
                <td className="py-2.5 font-semibold">INR {p.amount.toLocaleString()}</td>
                <td className="py-2.5 text-xs">{p.paymentMethod}</td>
                <td className="py-2.5"><StatusBadge status={p.status} /></td>
                <td className="py-2.5 text-right space-x-1.5">
                  {p.status === "SUCCESS" && (
                    <>
                      <button onClick={() => downloadBinary(`/fees/payments/${p.id}/receipt/pdf`, `receipt-${p.receiptNumber}.pdf`)} className="px-2.5 py-1 rounded-lg border text-xs inline-flex items-center gap-1 text-blue-700">
                        <Download className="w-3.5 h-3.5" /> Receipt PDF
                      </button>
                      {isFinance && (
                        <button
                          onClick={() => postData("/fees/refunds", { paymentId: p.id, amount: p.amount, reason: "Account adjustment" }).then(() => { notify("success", "Refund requested"); load(); })}
                          className="px-2 py-1 rounded-lg border text-xs text-rose-600"
                        >
                          Refund
                        </button>
                      )}
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      {isFinance && (
        <div className="grid lg:grid-cols-3 gap-6">
          <Panel title="Discounts & Scholarships">
            <div className="space-y-2 text-xs">
              {discounts.map((d) => <div key={d.id} className="p-2 rounded-lg bg-slate-50 flex justify-between"><b>{d.name}</b><span>{d.discountValue} ({d.discountType})</span></div>)}
              {scholarships.map((s) => <div key={s.id} className="p-2 rounded-lg border flex justify-between"><div><b>{s.name}</b><div className="text-slate-400">{s.criteria}</div></div><span>INR {s.amount}</span></div>)}
              <div className="pt-2 text-slate-400">Active fee rules: {structures.length}</div>
            </div>
          </Panel>

          <Panel title="School Expenses Ledger">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/fees/expenses", { ...expForm, amount: Number(expForm.amount) }).then(() => {
                  notify("success", "Expense recorded"); setExpForm({ ...expForm, description: "", amount: "" }); load();
                });
              }}
              className="grid grid-cols-2 gap-2 mb-4 text-xs"
            >
              <input required placeholder="Category" value={expForm.category} onChange={(e) => setExpForm({ ...expForm, category: e.target.value })} className="px-2.5 py-1.5 border rounded-lg" />
              <input required type="number" placeholder="Amount" value={expForm.amount} onChange={(e) => setExpForm({ ...expForm, amount: e.target.value })} className="px-2.5 py-1.5 border rounded-lg" />
              <input required placeholder="Description" value={expForm.description} onChange={(e) => setExpForm({ ...expForm, description: e.target.value })} className="col-span-2 px-2.5 py-1.5 border rounded-lg" />
              <button className="col-span-2 px-3 py-1.5 rounded-lg bg-blue-600 text-white font-semibold">Add Expense</button>
            </form>
            <div className="space-y-2 text-xs">
              {expenses.map((ex) => (
                <div key={ex.id} className="p-2.5 rounded-xl bg-slate-50 flex justify-between">
                  <div><b>{ex.category}</b> — {ex.description}</div>
                  <div className="font-bold">INR {ex.amount.toLocaleString()}</div>
                </div>
              ))}
            </div>
          </Panel>

          <Panel title="Refund Requests">
            <div className="space-y-2 text-xs">
              {refunds.map((r) => (
                <div key={r.id} className="p-2.5 rounded-xl border flex items-center justify-between">
                  <div>
                    <div className="font-semibold">Payment #{r.paymentId} — INR {r.amount}</div>
                    <div className="text-slate-500">{r.reason}</div>
                  </div>
                  <div className="flex items-center gap-2">
                    <StatusBadge status={r.status} />
                    {r.status === "REQUESTED" && (
                      <button onClick={() => patchData(`/fees/refunds/${r.id}`, { status: "APPROVED" }).then(load)} className="px-2 py-1 rounded bg-emerald-600 text-white">Approve</button>
                    )}
                  </div>
                </div>
              ))}
              {refunds.length === 0 && <EmptyState message="No refund requests." />}
            </div>
          </Panel>
        </div>
      )}

      <Modal open={!!checkoutTarget} title={`Razorpay Test / Sandbox Checkout (${checkoutTarget?.invoiceNumber || ""})`} onClose={() => setCheckoutTarget(null)}>
        <div className="space-y-4 text-sm">
          {!orderInfo ? (
            <>
              <div>
                <label className="text-xs font-semibold">Amount to Pay (INR — supports partial payments)</label>
                <input type="number" min={1} max={checkoutTarget?.balanceAmount} value={payAmount} onChange={(e) => setPayAmount(e.target.value)} className="mt-1 w-full px-3 py-2 border rounded-xl" />
              </div>
              <button onClick={initiateRazorpayOrder} className="w-full py-2.5 rounded-xl bg-blue-600 text-white font-semibold">
                Create Razorpay Gateway Order
              </button>
            </>
          ) : (
            <div className="space-y-3">
              <div className="p-3 rounded-xl bg-blue-50 border border-blue-200 text-xs space-y-1">
                <div className="font-bold text-blue-800 flex items-center gap-1.5"><ShieldCheck className="w-4 h-4" /> Gateway Order Ready ({orderInfo.sandboxMode ? "Sandbox Test Mode" : "Razorpay Test Key"})</div>
                <div>Order ID: <span className="font-mono">{orderInfo.gatewayOrderId}</span></div>
                {orderInfo.sandboxSuggestedPaymentId && <div>Test Payment ID: <span className="font-mono">{orderInfo.sandboxSuggestedPaymentId}</span></div>}
              </div>
              <button onClick={verifyOrder} className="w-full py-2.5 rounded-xl bg-emerald-600 text-white font-semibold">
                Verify HMAC-SHA256 Signature & Complete Payment
              </button>
            </div>
          )}
        </div>
      </Modal>
    </div>
  );
}
