// Gọi API cùng nguồn. Cookie phiên do trình duyệt tự gửi; mọi request ghi kèm header CSRF.

export class ApiError extends Error {
  constructor(public status: number, public code: string, message: string, public fields: Record<string, string> = {}) {
    super(message);
  }
}

function csrfToken(): string {
  const m = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  return m ? decodeURIComponent(m[1]) : '';
}

let onUnauthorized: (() => void) | null = null;
export function setUnauthorizedHandler(fn: () => void) { onUnauthorized = fn; }

export async function ensureCsrf(): Promise<void> {
  if (!csrfToken()) await fetch('/api/auth/csrf', { credentials: 'same-origin' });
}

export async function api<T>(path: string, init: RequestInit & { json?: unknown } = {}): Promise<T> {
  const method = (init.method || 'GET').toUpperCase();
  const headers = new Headers(init.headers);
  if (method !== 'GET') {
    await ensureCsrf();
    headers.set('X-XSRF-TOKEN', csrfToken());
  }
  let body = init.body;
  if (init.json !== undefined) {
    headers.set('Content-Type', 'application/json');
    body = JSON.stringify(init.json);
  }
  const res = await fetch(path, { ...init, method, headers, body, credentials: 'same-origin' });
  if (res.status === 401 && !path.startsWith('/api/auth/login')) {
    onUnauthorized?.();
    throw new ApiError(401, 'UNAUTHORIZED', 'Phiên đăng nhập đã hết. Hãy đăng nhập lại.');
  }
  if (res.status === 204) return undefined as T;
  const text = await res.text();
  const data = text ? safeJson(text) : null;
  if (!res.ok) {
    const d = (data || {}) as { code?: string; message?: string; fields?: Record<string, string> };
    throw new ApiError(res.status, d.code || String(res.status),
      d.message || (res.status === 403 ? 'Bạn không có quyền thực hiện thao tác này.' : 'Có lỗi khi gọi máy chủ.'), d.fields || {});
  }
  return data as T;
}

function safeJson(t: string): unknown {
  try { return JSON.parse(t); } catch { return null; }
}

export type Page<T> = { items: T[]; page: number; size: number; total: number; totalPages: number };

export function qs(params: Record<string, string | number | undefined | null>): string {
  const p = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) if (v !== undefined && v !== null && v !== '') p.set(k, String(v));
  const s = p.toString();
  return s ? `?${s}` : '';
}
