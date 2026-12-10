import { describe, expect, it } from "vitest";
import { DEMO_ACCOUNTS, ROLE_LABELS, ROLE_MENUS, ROLE_SLUGS } from "./roleConfig";
import type { RoleCode } from "../types";

const ALL_ROLES: RoleCode[] = [
  "SUPER_ADMIN",
  "SCHOOL_ADMIN",
  "PRINCIPAL",
  "TEACHER",
  "STUDENT",
  "PARENT",
  "ACCOUNTANT",
  "HR_MANAGER",
  "LIBRARIAN",
  "TRANSPORT_MANAGER",
  "RECEPTIONIST",
  "HOSTEL_WARDEN",
];

describe("roleConfig", () => {
  it("defines unique URL slugs and labels for all 12 roles", () => {
    const slugs = ALL_ROLES.map((r) => ROLE_SLUGS[r]);
    expect(new Set(slugs).size).toBe(12);
    for (const role of ALL_ROLES) {
      expect(ROLE_LABELS[role]).toBeTruthy();
      expect(ROLE_SLUGS[role]).toMatch(/^[a-z-]+$/);
    }
  });

  it("configures a dashboard item and non-empty menu for every role", () => {
    for (const role of ALL_ROLES) {
      const menu = ROLE_MENUS[role];
      expect(menu.length).toBeGreaterThan(2);
      expect(menu[0].module).toBe("dashboard");
    }
  });

  it("enforces least-privilege separation in role menus", () => {
    expect(ROLE_MENUS.STUDENT.some((m) => m.module === "audit" || m.module === "users")).toBe(false);
    expect(ROLE_MENUS.ACCOUNTANT.some((m) => m.module === "hr")).toBe(false);
    expect(ROLE_MENUS.LIBRARIAN.some((m) => m.module === "fees")).toBe(false);
    expect(DEMO_ACCOUNTS).toHaveLength(12);
  });
});
