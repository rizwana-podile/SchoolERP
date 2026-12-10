import axios from "axios";

const SESSION_KEY = "scholario_session_v1";

export const api = axios.create({
  baseURL: "/api",
  headers: { "Content-Type": "application/json" },
});

let refreshInFlight: Promise<string | null> | null = null;

async function attemptTokenRefresh(): Promise<string | null> {
  const raw = localStorage.getItem(SESSION_KEY);
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw);
    if (!parsed.refreshToken) return null;
    const res = await axios.post("/api/auth/refresh", { refreshToken: parsed.refreshToken });
    const nextSession = res.data?.data;
    if (nextSession?.accessToken) {
      localStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
      return nextSession.accessToken as string;
    }
  } catch {
    localStorage.removeItem(SESSION_KEY);
  }
  return null;
}

api.interceptors.request.use((cfg) => {
  const raw = localStorage.getItem(SESSION_KEY);
  if (raw) {
    try {
      const parsed = JSON.parse(raw);
      if (parsed.accessToken) {
        cfg.headers.Authorization = `Bearer ${parsed.accessToken}`;
      }
    } catch {
      // ignore corrupted session
    }
  }
  return cfg;
});

api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const original = err.config;
    if (err.response?.status === 401 && original && !original._retry && !String(original.url).includes("/auth/")) {
      original._retry = true;
      if (!refreshInFlight) {
        refreshInFlight = attemptTokenRefresh().finally(() => {
          refreshInFlight = null;
        });
      }
      const newToken = await refreshInFlight;
      if (newToken) {
        original.headers.Authorization = `Bearer ${newToken}`;
        return api(original);
      }
    }
    const msg = err.response?.data?.message || err.message || "Request failed";
    return Promise.reject(new Error(msg));
  }
);

export const getData = async <T,>(url: string): Promise<T> => (await api.get(url)).data.data as T;
export const postData = async <T,>(url: string, body?: unknown): Promise<T> => (await api.post(url, body)).data.data as T;
export const putData = async <T,>(url: string, body?: unknown): Promise<T> => (await api.put(url, body)).data.data as T;
export const patchData = async <T,>(url: string, body?: unknown): Promise<T> => (await api.patch(url, body)).data.data as T;
export const deleteData = async <T,>(url: string): Promise<T> => (await api.delete(url)).data.data as T;

export async function postMultipart<T>(url: string, formData: FormData): Promise<T> {
  const res = await api.post(url, formData, { headers: { "Content-Type": "multipart/form-data" } });
  return res.data.data as T;
}

export async function downloadBinary(url: string, filename: string) {
  const res = await api.get(url, { responseType: "blob" });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(res.data);
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
}
