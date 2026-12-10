import React, { useEffect, useState } from "react";
import { Plus } from "lucide-react";
import { getData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function LibraryFeature() {
  const { user, notify } = useAuth();
  const [books, setBooks] = useState<{ id: number; isbn: string; title: string; author: string; totalCopies: number; availableCopies: number; status: string }[]>([]);
  const [categories, setCategories] = useState<{ id: number; name: string }[]>([]);
  const [reservations, setReservations] = useState<{ id: number; bookId: number; requesterUserId: number; status: string; reservedAt?: string }[]>([]);
  const [issues, setIssues] = useState<{ id: number; bookId: number; borrowerName: string; issueDate: string; dueDate: string; overdueFine: number; status: string }[]>([]);
  const [bookForm, setBookForm] = useState({ isbn: "", title: "", author: "", publisher: "", categoryId: "", totalCopies: "3" });
  const [catName, setCatName] = useState("");
  const [returnNotes, setReturnNotes] = useState<Record<number, string>>({});
  const [issueForm, setIssueForm] = useState({ bookId: "1", borrowerUserId: "5", days: "14" });

  const isLibrarian = ["SUPER_ADMIN", "SCHOOL_ADMIN", "LIBRARIAN"].includes(user?.role || "");

  const load = () => {
    getData<typeof books>("/library/books").then((b) => {
      setBooks(b);
      if (b.length) setIssueForm((f) => ({ ...f, bookId: String(b[0].id) }));
    }).catch(() => {});
    getData<typeof categories>("/library/categories").then(setCategories).catch(() => {});
    getData<typeof reservations>("/library/reservations").then(setReservations).catch(() => {});
    getData<typeof issues>("/library/issues").then(setIssues).catch(() => {});
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      {isLibrarian && (
        <div className="grid lg:grid-cols-2 gap-6">
          <Panel title="Register Book in Catalog">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/library/books", {
                  ...bookForm,
                  categoryId: bookForm.categoryId ? Number(bookForm.categoryId) : undefined,
                  totalCopies: Number(bookForm.totalCopies),
                })
                  .then(() => { notify("success", "Book registered"); setBookForm({ isbn: "", title: "", author: "", publisher: "", categoryId: bookForm.categoryId, totalCopies: "3" }); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-2 gap-2 text-xs"
            >
              <input required placeholder="ISBN" value={bookForm.isbn} onChange={(e) => setBookForm({ ...bookForm, isbn: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="Book Title" value={bookForm.title} onChange={(e) => setBookForm({ ...bookForm, title: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="Author" value={bookForm.author} onChange={(e) => setBookForm({ ...bookForm, author: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <select value={bookForm.categoryId} onChange={(e) => setBookForm({ ...bookForm, categoryId: e.target.value })} className="px-2.5 py-2 border rounded-xl bg-white">
                <option value="">Default Category</option>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <div className="sm:col-span-2 flex gap-2">
                <input type="number" min={1} value={bookForm.totalCopies} onChange={(e) => setBookForm({ ...bookForm, totalCopies: e.target.value })} className="w-24 px-2.5 py-2 border rounded-xl" />
                <button className="flex-1 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add Book</button>
              </div>
            </form>
          </Panel>

          <Panel title="Issue Book & Categories">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/library/issue", { bookId: Number(issueForm.bookId), borrowerUserId: Number(issueForm.borrowerUserId), days: Number(issueForm.days) })
                  .then(() => { notify("success", "Book issued"); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-4 gap-2 text-xs mb-3"
            >
              <select value={issueForm.bookId} onChange={(e) => setIssueForm({ ...issueForm, bookId: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl bg-white">
                {books.map((b) => <option key={b.id} value={b.id}>{b.title} ({b.availableCopies} avail)</option>)}
              </select>
              <input type="number" placeholder="Borrower User ID" value={issueForm.borrowerUserId} onChange={(e) => setIssueForm({ ...issueForm, borrowerUserId: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Issue</button>
            </form>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/library/categories", { name: catName })
                  .then(() => { notify("success", "Category added"); setCatName(""); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="flex gap-2 text-xs pt-2 border-t"
            >
              <input required placeholder="New Category Name" value={catName} onChange={(e) => setCatName(e.target.value)} className="flex-1 px-2.5 py-1.5 border rounded-xl" />
              <button className="px-3 py-1.5 rounded-xl border font-semibold">Add Category</button>
            </form>
          </Panel>
        </div>
      )}

      <Panel title="Library Catalog">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">ISBN</th><th className="py-2">Title</th><th className="py-2">Author</th><th className="py-2">Copies</th><th className="py-2">Status</th><th className="py-2 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {books.map((b) => (
              <tr key={b.id}>
                <td className="py-2.5 font-mono text-xs">{b.isbn}</td>
                <td className="py-2.5 font-semibold">{b.title}</td>
                <td className="py-2.5 text-xs">{b.author}</td>
                <td className="py-2.5 text-xs">{b.availableCopies} / {b.totalCopies}</td>
                <td className="py-2.5"><StatusBadge status={b.status} /></td>
                <td className="py-2.5 text-right">
                  <button
                    onClick={() => postData("/library/reserve", { bookId: b.id }).then(() => notify("success", "Book reserved")).catch((er) => notify("error", er.message))}
                    className="px-2.5 py-1 rounded-lg border text-xs"
                  >
                    Reserve
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      <Panel title="Issued Books & Overdue Tracking">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs uppercase text-slate-500 border-b">
              <th className="py-2">Book #</th><th className="py-2">Borrower</th><th className="py-2">Issued</th><th className="py-2">Due Date</th><th className="py-2">Fine</th><th className="py-2">Status</th><th className="py-2 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {issues.map((i) => (
              <tr key={i.id}>
                <td className="py-2.5 text-xs">#{i.bookId}</td>
                <td className="py-2.5 font-medium">{i.borrowerName}</td>
                <td className="py-2.5 text-xs">{i.issueDate}</td>
                <td className="py-2.5 text-xs">{i.dueDate}</td>
                <td className="py-2.5 text-xs">INR {i.overdueFine}</td>
                <td className="py-2.5"><StatusBadge status={i.status} /></td>
                <td className="py-2.5 text-right space-x-1.5">
                  {isLibrarian && i.status !== "RETURNED" && (
                    <>
                      <select
                        value={returnNotes[i.id] || "GOOD"}
                        onChange={(e) => setReturnNotes({ ...returnNotes, [i.id]: e.target.value })}
                        className="px-1.5 py-1 rounded-lg border text-xs bg-white"
                      >
                        <option value="GOOD">Good</option>
                        <option value="DAMAGED">Damaged</option>
                        <option value="LOST">Lost</option>
                      </select>
                      <button onClick={() => postData(`/library/renew/${i.id}`).then(() => { notify("success", "Renewed +7 days"); load(); })} className="px-2 py-1 rounded-lg border text-xs">Renew +7d</button>
                      <button onClick={() => postData(`/library/return/${i.id}`, { conditionNote: returnNotes[i.id] || "GOOD" }).then(() => { notify("success", "Book returned"); load(); })} className="px-2 py-1 rounded-lg bg-emerald-600 text-white text-xs">Return</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>

      <Panel title="Book Reservations">
        <div className="space-y-2 text-xs">
          {reservations.map((r) => (
            <div key={r.id} className="p-2.5 rounded-xl border flex justify-between items-center">
              <span>Book #{r.bookId} • User #{r.requesterUserId}</span>
              <StatusBadge status={r.status} />
            </div>
          ))}
          {reservations.length === 0 && <div className="text-slate-500 py-2">No active book reservations.</div>}
        </div>
      </Panel>
    </div>
  );
}
