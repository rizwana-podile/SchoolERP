import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { FeesFinanceFeature } from "./FeesFinanceFeature";
import * as api from "../../services/api";

vi.mock("../../services/api", () => ({
  getData: vi.fn(),
  postData: vi.fn(),
  patchData: vi.fn(),
  downloadBinary: vi.fn(),
}));

const mockNotify = vi.fn();

vi.mock("../../context/AuthContext", () => ({
  useAuth: () => ({
    user: { id: 7, fullName: "Ramesh Accountant", email: "accountant@scholario.demo", role: "ACCOUNTANT", schoolId: 1 },
    ready: true,
    setSession: vi.fn(),
    logout: vi.fn(),
    notify: mockNotify,
  }),
}));

describe("FeesFinanceFeature", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(api.getData).mockImplementation(async (url: string) => {
      if (url === "/fees/invoices") {
        return [
          {
            id: 1,
            studentId: 1,
            invoiceNumber: "INV-2026-001",
            title: "Term 2 Tuition Fee",
            installmentLabel: "TERM-2",
            dueDate: "2026-06-15",
            totalAmount: 15000,
            discountAmount: 500,
            paidAmount: 0,
            balanceAmount: 14500,
            status: "PENDING",
          },
        ];
      }
      if (url === "/academics/classes") return [{ id: 2, name: "Grade 10" }];
      if (url === "/fees/categories") return [{ id: 1, code: "TUITION", name: "Tuition Fee" }];
      if (url === "/students?size=100") return { content: [{ id: 1, fullName: "Aarav Sharma" }] };
      return [];
    });
  });

  it("loads invoices and creates a Razorpay sandbox payment order", async () => {
    vi.mocked(api.postData).mockResolvedValue({
      paymentId: 55,
      gatewayOrderId: "order_sandbox_55",
      sandboxMode: true,
      sandboxSuggestedPaymentId: "pay_sandbox_55",
      sandboxTestSignature: "sig_hmac_55",
    });

    render(<FeesFinanceFeature />);

    await waitFor(() => {
      expect(screen.getByText("INV-2026-001")).toBeInTheDocument();
      expect(screen.getByText("Term 2 Tuition Fee")).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole("button", { name: /Pay Online/i }));
    await waitFor(() => {
      expect(screen.getByText(/Razorpay Test \/ Sandbox Checkout/)).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole("button", { name: /Create Razorpay Gateway Order/i }));

    await waitFor(() => {
      expect(api.postData).toHaveBeenCalledWith("/fees/payments/create-order", { invoiceId: 1, amount: 14500 });
      expect(screen.getByText(/order_sandbox_55/)).toBeInTheDocument();
    });
  });
});
