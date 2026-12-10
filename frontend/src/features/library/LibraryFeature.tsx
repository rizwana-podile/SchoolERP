import React, { useEffect, useState } from "react";
import { Plus } from "lucide-react";
import { getData, postData } from "../../services/api";
import { Panel, StatusBadge } from "../../components/UiPrimitives";
import { useAuth } from "../../context/AuthContext";

export function LibraryFeature() {
  const { user, notify } = useAuth();
  const [books, setBooks] = useState<{ id: number; isbn: string; title: string; author: string; totalCopies: number; availableCopies: number; status: string }[]>([]);
  const [issues, setIssues] = useState<{ id: number; bookId: number; borrowerName: string; issueDate: string; dueDate: string; overdueFine: number; status: string }[]>([]);
  const [bookForm, setBookForm] = useState({ isbn: "", title: "", author: "", publisher: "", totalCopies: "3" });
  const [issueForm, setIssueForm] = useState({ bookId: "1", borrowerUserId: "5", days: "14" });

  const isLibrarian = ["SUPER_ADMIN", "SCHOOL_ADMIN", "LIBRARIAN"].includes(user?.role || "");

  const load = () => {
    getData<typeof books>("/library/books").then((b) => {
      setBooks(b);
      if (b.length) setIssueForm((f) => ({ ...f, bookId: String(b[0].id) }));
    }).catch(() => {});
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
                postData("/library/books", { ...bookForm, totalCopies: Number(bookForm.totalCopies) })
                  .then(() => { notify("success", "Book registered"); setBookForm({ isbn: "", title: "", author: "", publisher: "", totalCopies: "3" }); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-2 gap-2 text-xs"
            >
              <input required placeholder="ISBN" value={bookForm.isbn} onChange={(e) => setBookForm({ ...bookForm, isbn: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="Book Title" value={bookForm.title} onChange={(e) => setBookForm({ ...bookForm, title: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <input required placeholder="Author" value={bookForm.author} onChange={(e) => setBookForm({ ...bookForm, author: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <div className="flex gap-2">
                <input type="number" min={1} value={bookForm.totalCopies} onChange={(e) => setBookForm({ ...bookForm, totalCopies: e.target.value })} className="w-20 px-2.5 py-2 border rounded-xl" />
                <button className="flex-1 py-2 rounded-xl bg-blue-600 text-white font-semibold inline-flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add Book</button>
              </div>
            </form>
          </Panel>

          <Panel title="Issue Book">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                postData("/library/issue", { bookId: Number(issueForm.bookId), borrowerUserId: Number(issueForm.borrowerUserId), days: Number(issueForm.days) })
                  .then(() => { notify("success", "Book issued"); load(); })
                  .catch((er) => notify("error", er.message));
              }}
              className="grid sm:grid-cols-4 gap-2 text-xs"
            >
              <select value={issueForm.bookId} onChange={(e) => setIssueForm({ ...issueForm, bookId: e.target.value })} className="sm:col-span-2 px-2.5 py-2 border rounded-xl bg-white">
                {books.map((b) => <option key={b.id} value={b.id}>{b.title} ({b.availableCopies} avail)</option>)}
              </select>
              <input type="number" placeholder="Borrower User ID" value={issueForm.borrowerUserId} onChange={(e) => setIssueForm({ ...issueForm, borrowerUserId: e.target.value })} className="px-2.5 py-2 border rounded-xl" />
              <button className="py-2 rounded-xl bg-blue-600 text-white font-semibold">Issue</button>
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
                      <button onClick={() => postData(`/library/renew/${i.id}`).then(load)} className="px-2 py-1 rounded-lg border text-xs">Renew +7d</button>
                      <button onClick={() => postData(`/library/return/${i.id}`, {}).then(load)} className="px-2 py-1 rounded-lg bg-emerald-600 text-white text-xs">Return</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Panel>
    </div>
  );
}
