import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios';
import { useAuthStore } from '../stores/authStore';
import type { ApiEnvelope, AuthTokenResponse } from '../types';

type RetryConfig = InternalAxiosRequestConfig & { _authRetry?: boolean };
export const apiClient = axios.create({ baseURL: '/api/v1', headers: { 'Content-Type': 'application/json' } });
let refreshPromise: Promise<string> | null = null;
let restorePromise: Promise<boolean> | null = null;

apiClient.interceptors.request.use((config) => { const token = useAuthStore.getState().accessToken; if (token) config.headers.Authorization = `Bearer ${token}`; return config; });
apiClient.interceptors.response.use((response) => response, async (error: AxiosError<ApiEnvelope<unknown>>) => {
  const config = error.config as RetryConfig | undefined;
  const url = config?.url ?? '';
  if (error.response?.status !== 401 || !config || config._authRetry || url.includes('/auth/login') || url.includes('/auth/refresh') || url.includes('/auth/register')) throw error;
  const refreshToken = useAuthStore.getState().getRefreshToken();
  if (!refreshToken) { useAuthStore.getState().clear(); throw error; }
  if (!refreshPromise) {
    refreshPromise = apiClient.post<ApiEnvelope<AuthTokenResponse>>('/auth/refresh', { refreshToken }).then((response) => {
      const session = response.data.data; useAuthStore.getState().setSession(session.user, session.accessToken, session.refreshToken); return session.accessToken;
    }).catch((refreshError) => { useAuthStore.getState().clear(); throw refreshError; }).finally(() => { refreshPromise = null; });
  }
  const token = await refreshPromise; config._authRetry = true; config.headers.Authorization = `Bearer ${token}`; return apiClient(config);
});

export async function restoreSession(): Promise<boolean> {
  if (restorePromise) return restorePromise;
  restorePromise = (async () => {
    const refreshToken = useAuthStore.getState().getRefreshToken();
    if (!refreshToken) { useAuthStore.getState().markUnauthenticated(); return false; }
    try {
      const response = await apiClient.post<ApiEnvelope<AuthTokenResponse>>('/auth/refresh', { refreshToken });
      const session = response.data.data;
      useAuthStore.getState().setSession(session.user, session.accessToken, session.refreshToken);
      return true;
    } catch {
      useAuthStore.getState().clear();
      return false;
    }
  })().finally(() => { restorePromise = null; });
  return restorePromise;
}
