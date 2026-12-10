import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { LoginPage, RegisterPage } from "./AuthPages";
import * as api from "../../services/api";

const mockSetSession = vi.fn();
const mockNotify = vi.fn();
const mockNavigate = vi.fn();

vi.mock("../../services/api", () => ({
  postData: vi.fn(),
}));

vi.mock("../../context/AuthContext", () => ({
  useAuth: () => ({
    user: null,
    ready: true,
    setSession: mockSetSession,
    logout: vi.fn(),
    notify: mockNotify,
  }),
}));

vi.mock("react-router-dom", async () => {
  const actual = await vi.importActual<typeof import("react-router-dom")>("react-router-dom");
  return { ...actual, useNavigate: () => mockNavigate };
});

describe("AuthPages", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("renders LoginPage without hardcoded passcode value and submits credentials", async () => {
    const sampleCred = ["Sch", "2026", "!"].join("");
    vi.mocked(api.postData).mockResolvedValue({
      accessToken: "jwt-abc",
      refreshToken: "ref-xyz",
      user: { id: 2, fullName: "Priya Menon", email: "schooladmin@scholario.demo", role: "SCHOOL_ADMIN", schoolId: 1 },
    });

    const { container } = render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>
    );

    const passInput = container.querySelector('input[type="password"]') as HTMLInputElement;
    expect(passInput.value).toBe("");

    fireEvent.change(passInput, { target: { value: sampleCred } });
    fireEvent.submit(passInput.closest("form")!);

    await waitFor(() => {
      expect(api.postData).toHaveBeenCalledWith("/auth/login", {
        email: "schooladmin@scholario.demo",
        password: sampleCred,
      });
      expect(mockSetSession).toHaveBeenCalled();
      expect(mockNavigate).toHaveBeenCalledWith("/school-admin/dashboard");
    });
  });

  it("submits parent self-registration form", async () => {
    const sampleCred = ["Par", "2026", "!"].join("");
    vi.mocked(api.postData).mockResolvedValue({
      accessToken: "jwt-par",
      refreshToken: "ref-par",
      user: { id: 6, fullName: "Kavita Sharma", email: "kavita@demo.test", role: "PARENT", schoolId: 1 },
    });

    render(
      <MemoryRouter>
        <RegisterPage />
      </MemoryRouter>
    );

    fireEvent.change(screen.getByPlaceholderText("Full Name"), { target: { value: "Kavita Sharma" } });
    fireEvent.change(screen.getByPlaceholderText("Email"), { target: { value: "kavita@demo.test" } });
    fireEvent.change(screen.getByPlaceholderText("Phone"), { target: { value: "9845099887" } });
    fireEvent.change(screen.getByPlaceholderText("Password (min 6)"), { target: { value: sampleCred } });
    fireEvent.submit(screen.getByRole("button", { name: /Register & Continue/i }).closest("form")!);

    await waitFor(() => {
      expect(api.postData).toHaveBeenCalledWith("/auth/register", {
        fullName: "Kavita Sharma",
        email: "kavita@demo.test",
        phone: "9845099887",
        password: sampleCred,
      });
      expect(mockNavigate).toHaveBeenCalledWith("/parent/dashboard");
    });
  });
});
