import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Users } from "lucide-react";
import {
  ConfirmDialog,
  EmptyState,
  ErrorBanner,
  KpiCard,
  Modal,
  Panel,
  StatusBadge,
} from "./UiPrimitives";

describe("UiPrimitives", () => {
  it("formats status badges and renders positive vs pending styles", () => {
    render(
      <div>
        <StatusBadge status="PARTIALLY_PAID" />
        <StatusBadge status="ENROLLED" />
      </div>
    );
    expect(screen.getByText("PARTIALLY PAID")).toBeInTheDocument();
    expect(screen.getByText("ENROLLED")).toHaveClass("text-emerald-700");
  });

  it("renders KpiCard and Panel content cleanly", () => {
    render(
      <Panel title="Admissions Queue" subtitle="Pending verification">
        <KpiCard label="Applicants" value={42} hint="Updated now" icon={Users} accent="indigo" />
      </Panel>
    );
    expect(screen.getByText("Admissions Queue")).toBeInTheDocument();
    expect(screen.getByText("42")).toBeInTheDocument();
    expect(screen.getByText("Updated now")).toBeInTheDocument();
  });

  it("renders ErrorBanner alert and EmptyState message", () => {
    render(
      <>
        <ErrorBanner error="Failed to load invoices" />
        <EmptyState message="Nothing matches filters" />
      </>
    );
    expect(screen.getByRole("alert")).toHaveTextContent("Failed to load invoices");
    expect(screen.getByText("Nothing matches filters")).toBeInTheDocument();
  });

  it("controls Modal and ConfirmDialog visibility and callbacks", () => {
    const onClose = vi.fn();
    const onConfirm = vi.fn();
    render(
      <>
        <Modal open={true} title="Edit Record" onClose={onClose}>
          <p>Inside Modal</p>
        </Modal>
        <ConfirmDialog
          open={true}
          title="Withdraw Student"
          message="Are you sure?"
          confirmLabel="Confirm Withdraw"
          onCancel={onClose}
          onConfirm={onConfirm}
        />
      </>
    );
    expect(screen.getByText("Inside Modal")).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: "Confirm Withdraw" }));
    expect(onConfirm).toHaveBeenCalledTimes(1);
    fireEvent.click(screen.getAllByRole("button", { name: "Close modal" })[0]);
    expect(onClose).toHaveBeenCalledTimes(1);
  });
});
