import { create } from 'zustand';
import type { User } from '../types';

const REFRESH_TOKEN_KEY = 'lottery_admin_demo_refresh_token';
type AuthStatus = 'restoring' | 'authenticated' | 'unauthenticated';
interface AuthState { user: User | null; accessToken: string | null; authStatus: AuthStatus; setSession: (user: User, accessToken: string, refreshToken: string) => void; setUser: (user: User) => void; setAccessToken: (token: string) => void; markUnauthenticated: () => void; clear: () => void; getRefreshToken: () => string | null; }
export const useAuthStore = create<AuthState>((set) => ({
  user: null, accessToken: null, authStatus: 'restoring',
  setSession: (user, accessToken, refreshToken) => { localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken); set({ user, accessToken, authStatus: 'authenticated' }); },
  setUser: (user) => set({ user }),
  setAccessToken: (accessToken) => set({ accessToken }),
  markUnauthenticated: () => set({ user: null, accessToken: null, authStatus: 'unauthenticated' }),
  clear: () => { localStorage.removeItem(REFRESH_TOKEN_KEY); set({ user: null, accessToken: null, authStatus: 'unauthenticated' }); },
  getRefreshToken: () => localStorage.getItem(REFRESH_TOKEN_KEY),
}));
