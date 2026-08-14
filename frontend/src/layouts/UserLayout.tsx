import { Layout, message } from 'antd';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { apiClient } from '../api/apiClient';
import { useAuthStore } from '../stores/authStore';

export function UserLayout() {
  const user = useAuthStore((state) => state.user);
  const clear = useAuthStore((state) => state.clear);
  const navigate = useNavigate();
  const logout = async () => {
    const refreshToken = useAuthStore.getState().getRefreshToken();
    try { if (refreshToken) await apiClient.post('/auth/logout', { refreshToken }); } catch { message.info('已退出本地登录'); }
    clear(); navigate('/login', { replace: true });
  };
  const displayName = user?.nickname ?? user?.username ?? '用户';
  return <Layout className="user-layout">
    <Layout.Header className="user-header">
      <Link to="/stores" className="user-brand">lottery_admin</Link>
      <nav className="user-nav" aria-label="用户导航">
        <NavLink to="/stores" className={({ isActive }) => isActive ? 'user-nav-link active' : 'user-nav-link'}>门店选号</NavLink>
        <NavLink to="/orders" className={({ isActive }) => isActive ? 'user-nav-link active' : 'user-nav-link'}>我的订单</NavLink>
        <NavLink to="/profile" className={({ isActive }) => isActive ? 'user-nav-link active' : 'user-nav-link'}>个人中心</NavLink>
      </nav>
      <span className="user-name">{displayName}</span>
      <button type="button" className="user-logout" onClick={() => void logout()}>退出登录</button>
    </Layout.Header>
    <div className="user-demo-notice">技术演示系统，不提供真实交易服务。</div>
    <Layout.Content className="user-content"><Outlet /></Layout.Content>
  </Layout>;
}
