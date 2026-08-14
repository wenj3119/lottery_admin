import { Spin } from 'antd';
import { Navigate } from 'react-router-dom';
import { useAuthStore } from '../stores/authStore';
import type { UserRole } from '../types';

export function getDefaultRoute(role: UserRole): string {
  switch (role) {
    case 'PLATFORM_ADMIN':
      return '/admin/stores';
    case 'STORE_STAFF':
      return '/staff/orders';
    case 'USER':
    default:
      return '/stores';
  }
}

export function AuthRestorationLoading() {
  return <div style={{ display: 'grid', minHeight: '40vh', placeItems: 'center' }}><Spin size="large" tip="正在恢复登录状态…" /></div>;
}

export function RoleAwareHomeRedirect() {
  const status = useAuthStore((state) => state.authStatus);
  const user = useAuthStore((state) => state.user);
  if (status === 'restoring') return <AuthRestorationLoading />;
  if (status !== 'authenticated' || !user) return <Navigate to="/login" replace />;
  return <Navigate to={getDefaultRoute(user.role)} replace />;
}
