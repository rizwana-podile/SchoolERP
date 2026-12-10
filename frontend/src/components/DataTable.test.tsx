import { describe, expect, it } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { DataTable } from "./DataTable";

interface SampleRow {
  id: number;
  name: string;
  grade: string;
}

const columns = [
  { key: "name", header: "Student", render: (r: SampleRow) => r.name },
  { key: "grade", header: "Class", render: (r: SampleRow) => r.grade },
];

describe("DataTable", () => {
  it("renders loading skeletons, error state, and empty state", () => {
    const { rerender } = render(<DataTable rows={[]} columns={columns} rowKey={(r) => r.id} loading={true} />);
    expect(document.querySelectorAll(".animate-pulse").length).toBe(3);

    rerender(<DataTable rows={[]} columns={columns} rowKey={(r) => r.id} error="Database timeout" />);
    expect(screen.getByText("Database timeout")).toBeInTheDocument();

    rerender(<DataTable rows={[]} columns={columns} rowKey={(r) => r.id} emptyMessage="No students enrolled" />);
    expect(screen.getByText("No students enrolled")).toBeInTheDocument();
  });

  it("paginates rows across Prev and Next controls", () => {
    const rows: SampleRow[] = Array.from({ length: 5 }, (_, i) => ({
      id: i + 1,
      name: `Student ${i + 1}`,
      grade: "Grade 10",
    }));
    render(<DataTable rows={rows} columns={columns} rowKey={(r) => r.id} pageSize={2} />);
    expect(screen.getByText("Student 1")).toBeInTheDocument();
    expect(screen.queryByText("Student 3")).not.toBeInTheDocument();

    fireEvent.click(screen.getByRole("button", { name: "Next" }));
    expect(screen.getByText("Student 3")).toBeInTheDocument();
    expect(screen.getByText(/Page 2 of 3/)).toBeInTheDocument();

    fireEvent.click(screen.getByRole("button", { name: "Prev" }));
    expect(screen.getByText("Student 1")).toBeInTheDocument();
  });
});
