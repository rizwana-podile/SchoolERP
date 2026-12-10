import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { LandingPage } from "./LandingPage";
import * as api from "../services/api";

vi.mock("../services/api", () => ({
  getData: vi.fn(),
  postData: vi.fn(),
}));

describe("LandingPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(api.getData).mockResolvedValue([
      { id: 1, name: "SCHOLARIO Heritage Public School", city: "Bengaluru", affiliationBoard: "CBSE" },
    ]);
  });

  it("renders campus directory and submits online admission application", async () => {
    vi.mocked(api.postData).mockResolvedValue({ applicationNumber: "ADM-2026-0099" });
    render(
      <MemoryRouter>
        <LandingPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText(/SCHOLARIO Heritage Public School/)).toBeInTheDocument();
    });

    fireEvent.change(screen.getByPlaceholderText("Student Full Name"), { target: { value: "Ananya Rao" } });
    fireEvent.change(screen.getByPlaceholderText("Parent / Guardian Name"), { target: { value: "Suresh Rao" } });
    fireEvent.change(screen.getByPlaceholderText("Parent Phone"), { target: { value: "9845011223" } });
    fireEvent.change(screen.getByPlaceholderText("Parent Email"), { target: { value: "suresh@demo.test" } });

    fireEvent.submit(screen.getByRole("button", { name: /Submit Admission Application/i }).closest("form")!);

    await waitFor(() => {
      expect(api.postData).toHaveBeenCalledWith(
        "/public/admissions",
        expect.objectContaining({ applicantName: "Ananya Rao", schoolId: 1 })
      );
      expect(screen.getByText(/ADM-2026-0099/)).toBeInTheDocument();
    });
  });
});
