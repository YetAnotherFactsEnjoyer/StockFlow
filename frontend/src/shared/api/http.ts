const API_BASE_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8082')
  .replace(/\/$/, '');

export const ACCESS_TOKEN_KEY = 'stockflow.accessToken';
export const WORKSPACE_ID_KEY = 'stockflow.workspaceId';

export class ApiError extends Error {
  status: number;
  code: string;

  constructor(status: number, code: string, message: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

export function getAccessToken() {
  return window.localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function setAccessToken(accessToken: string) {
  window.localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
}

export function clearSession() {
  window.localStorage.removeItem(ACCESS_TOKEN_KEY);
  window.localStorage.removeItem(WORKSPACE_ID_KEY);
}

export function getWorkspaceId() {
  return window.localStorage.getItem(WORKSPACE_ID_KEY);
}

export function setWorkspaceId(workspaceId: string) {
  window.localStorage.setItem(WORKSPACE_ID_KEY, workspaceId);
}

export function clearWorkspaceId() {
  window.localStorage.removeItem(WORKSPACE_ID_KEY);
}

export async function apiRequest<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  const token = getAccessToken();

  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers,
  });

  if (!response.ok) {
    let error: { code?: string; message?: string } = {};
    try {
      error = await response.json() as typeof error;
    } catch {
      // Keep the HTTP status as the useful fallback when the response is empty.
    }

    if (response.status === 401 && token) {
      clearSession();
      window.dispatchEvent(new CustomEvent('stockflow:unauthorized'));
    }

    throw new ApiError(
      response.status,
      error.code ?? 'REQUEST_FAILED',
      error.message ?? `Request failed (${response.status})`,
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export function requireWorkspaceId() {
  const workspaceId = getWorkspaceId();
  if (!workspaceId) {
    throw new Error('Complete workspace setup before using this feature.');
  }
  return workspaceId;
}
