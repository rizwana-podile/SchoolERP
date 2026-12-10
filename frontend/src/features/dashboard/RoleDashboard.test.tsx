import { beforeEach, describe, expect, it, vi } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { RoleDashboard } from "./RoleDashboard";
import * as api from "../../services/api";

let activeRole: string = "SCHOOL_ADMIN";

vi.mock("../../services/api", () => ({
  getData: vi.fn(),
}));

vi.mock("../../context/AuthContext", () => ({
  useAuth: () => ({
    user: { id: 2, fullName: "Demo Admin", email: "admin@scholario.demo", role: activeRole, schoolId: 1 },
    ready: true,
    setSession: vi.fn(),
    logout: vi.fn(),
    notify: vi.fn(),
  }),
}));

describe("RoleDashboard", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("renders Principal / School Admin KPI metrics from analytics API", async () => {
    activeRole = "SCHOOL_ADMIN";
    vi.mocked(api.getData).mockResolvedValue({
      role: "SCHOOL_ADMIN",
      kpis: {
        totalStudents: 480,
        totalClasses: 14,
        todayPresent: 452,
        todayAttendanceTotal: 470,
        feeCollected: 185000,
        feeOutstanding: 42000,
        pendingAdmissions: 7,
      },
      chartData: [{ name: "Jan", collected: 185000 }],
      secondaryChart: [{ name: "PRESENT", value: 452 }],
      demoModeNotice: true,
    });

    render(
      <MemoryRouter>
        <RoleDashboard />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText("480")).toBeInTheDocument();
      expect(screen.getByText(/452 \/ 470/)).toBeInTheDocument();
      expect(screen.getByText(/185,000/)).toBeInTheDocument();
    });
  });

  it("renders Super Admin platform metrics", async () => {
    activeRole = "SUPER_ADMIN";
    vi.mocked(api.getData).mockResolvedValue({
      role: "SUPER_ADMIN",
      kpis: { totalSchools: 3, activeSchools: 3, totalStudents: 1200, totalUsers: 85 },
      chartData: [],
      secondaryChart: [],
      demoModeNotice: false,
    });

    render(
      <MemoryRouter>
        <RoleDashboard />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText("Total Schools")).toBeInTheDocument();
      expect(screen.getByText("1200")).toBeInTheDocument();
    });
  });
});
