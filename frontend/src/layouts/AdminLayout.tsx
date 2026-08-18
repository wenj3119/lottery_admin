import { Layout, message } from 'antd';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { apiClient } from '../api/apiClient';
import { useAuthStore } from '../stores/authStore';
import { adminNavigationForRole } from '../adminNavigation.mjs';

export function AdminLayout() {
  const user = useAuthStore((state) => state.user);
  const clear = useAuthStore((state) => state.clear);
  const navigate = useNavigate();
  const logout = async () => {
    const refreshToken = useAuthStore.getState().getRefreshToken();
    try { if (refreshToken) await apiClient.post('/auth/logout', { refreshToken }); } catch { message.info('已退出本地登录'); }
    clear();
    navigate('/login', { replace: true });
  };
  const displayName = user?.nickname ?? user?.username ?? '管理员';
  const navigation = adminNavigationForRole(user?.role ?? 'USER');
  return <Layout className="admin-layout">
    <Layout.Header className="admin-header">
      <Link to="/admin/stores" className="admin-brand">lottery_admin <span>DEMO</span></Link>
      <nav className="admin-nav" aria-label="平台管理员导航">
        {navigation.map((item) => <NavLink key={item.to} to={item.to} className={({ isActive }) => isActive ? 'admin-nav-link active' : 'admin-nav-link'}>{item.label}</NavLink>)}
      </nav>
      <span className="admin-name">{displayName}</span>
      <button type="button" className="admin-logout" onClick={() => void logout()}>退出登录</button>
    </Layout.Header>
    <div className="admin-demo-notice">技术演示后台，不提供真实彩票销售、支付、中奖或派奖服务。</div>
    <Layout.Content className="admin-content"><Outlet /></Layout.Content>
  </Layout>;
}
