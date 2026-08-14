import { Navigate, Outlet } from 'react-router-dom';
import { useAuthStore } from '../stores/authStore';
import { AuthRestorationLoading, getDefaultRoute } from '../router/defaultRoute';
export function RequireAuth() {
  const status = useAuthStore((state) => state.authStatus);
  const accessToken = useAuthStore((state) => state.accessToken);
  if (status === 'restoring') return <AuthRestorationLoading />;
  return status === 'authenticated' && accessToken ? <Outlet /> : <Navigate to="/login" replace />;
}
export function RequireRole({ allowedRoles }: { allowedRoles: Array<'USER' | 'STORE_STAFF' | 'PLATFORM_ADMIN'> }) {
  const status = useAuthStore((state) => state.authStatus);
  const role = useAuthStore((state) => state.user?.role);
  if (status === 'restoring') return <AuthRestorationLoading />;
  if (role && allowedRoles.includes(role)) return <Outlet />;
  return <Navigate to={role ? getDefaultRoute(role) : '/login'} replace />;
}
