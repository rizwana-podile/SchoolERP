export type RoleCode =
  | "SUPER_ADMIN"
  | "SCHOOL_ADMIN"
  | "PRINCIPAL"
  | "TEACHER"
  | "STUDENT"
  | "PARENT"
  | "ACCOUNTANT"
  | "HR_MANAGER"
  | "LIBRARIAN"
  | "TRANSPORT_MANAGER"
  | "RECEPTIONIST"
  | "HOSTEL_WARDEN";

export interface AuthUser {
  id: number;
  schoolId: number | null;
  schoolName: string;
  fullName: string;
  email: string;
  phone?: string;
  role: RoleCode;
  status: string;
  permissions: string[];
}

export interface AuthSession {
  accessToken: string;
  refreshToken: string;
  user: AuthUser;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
