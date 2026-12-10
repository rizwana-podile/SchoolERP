import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { StudentsParentsFeature } from "./StudentsParentsFeature";
import * as api from "../../services/api";

vi.mock("../../services/api", () => ({
  getData: vi.fn(),
  postData: vi.fn(),
  putData: vi.fn(),
  patchData: vi.fn(),
  postMultipart: vi.fn(),
  downloadBinary: vi.fn(),
}));

const mockNotify = vi.fn();

vi.mock("../../context/AuthContext", () => ({
  useAuth: () => ({
    user: { id: 2, fullName: "Priya Principal", email: "principal@scholario.demo", role: "PRINCIPAL", schoolId: 1 },
    ready: true,
    setSession: vi.fn(),
    logout: vi.fn(),
    notify: mockNotify,
  }),
}));

describe("StudentsParentsFeature", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(api.getData).mockImplementation(async (url: string) => {
      if (url.startsWith("/students?")) {
        return {
          content: [
            {
              id: 1,
              admissionNumber: "ADM-101",
              studentCode: "STU-101",
              fullName: "Aarav Sharma",
              dateOfBirth: "2011-05-10",
              gender: "MALE",
              bloodGroup: "O+",
              currentClassId: 2,
              currentSectionId: 2,
              rollNumber: 1,
              status: "ACTIVE",
            },
          ],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 50,
        };
      }
      if (url === "/academics/classes") return [{ id: 2, name: "Grade 10" }];
      if (url === "/academics/sections") return [{ id: 2, classRoomId: 2, name: "A" }];
      if (url === "/academics/years") return [{ id: 1, name: "2026-27", current: true }];
      if (url === "/parents") return [{ id: 1, fullName: "Rajesh Sharma", email: "rajesh@demo.test", phone: "9900112233" }];
      return [];
    });
  });

  it("renders student roster and confirms withdrawal via ConfirmDialog", async () => {
    vi.mocked(api.patchData).mockResolvedValue({});
    render(<StudentsParentsFeature />);

    await waitFor(() => {
      expect(screen.getByText("Aarav Sharma")).toBeInTheDocument();
      expect(screen.getAllByText(/ADM-101/).length).toBeGreaterThanOrEqual(1);
    });

    fireEvent.click(screen.getByRole("button", { name: "Withdraw" }));
    await waitFor(() => {
      expect(screen.getByText("Confirm Student Withdrawal")).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole("button", { name: "Withdraw Student" }));
    await waitFor(() => {
      expect(api.patchData).toHaveBeenCalledWith("/students/1/status", { status: "WITHDRAWN" });
    });
  });
});
