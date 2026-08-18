import { StrictMode, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ConfigProvider, Layout, Typography } from 'antd';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { restoreSession } from './api/apiClient';
import { RequireAuth, RequireRole } from './components/RequireAuth';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { ProfilePage } from './pages/ProfilePage';
import './style.css';
import { AdminStoreDetailPage, AdminStoresPage, StaffStorePage, StaffUsersPage, StoreDetailPage, StoresPage } from './pages/StorePages';
import { AdminGameDetailPage, AdminGamesPage, StoreGameDetailPage } from './pages/GamePages';
import { SelectionPage } from './pages/SelectionPage';
import { OrderConfirmPage, OrderDetailPage, OrdersPage } from './pages/OrderPages';
import { StaffOrdersPage } from './pages/StaffOrdersPage';
import { RoleAwareHomeRedirect } from './router/defaultRoute';
import { UserLayout } from './layouts/UserLayout';
import { AdminLayout } from './layouts/AdminLayout';
import { useAuthStore } from './stores/authStore';

const queryClient = new QueryClient();
function App() {
  const role = useAuthStore((state) => state.user?.role);
  useEffect(() => { void restoreSession(); }, []);
  const sharedShell = role === 'STORE_STAFF' && <div className="shared-brand"><Typography.Title>lottery_admin</Typography.Title><Typography.Paragraph>数字选择 + 门店订单协同 + 后台管理技术演示平台</Typography.Paragraph><div className="notice">技术演示系统，不提供真实交易服务。所有付款、凭证与订单流程均为模拟演示。</div></div>;
  return <Layout className="app"><Layout.Content className="content">{sharedShell}<Routes><Route path="/" element={<RoleAwareHomeRedirect />} /><Route path="/login" element={<LoginPage />} /><Route path="/register" element={<RegisterPage />} /><Route element={<RequireAuth />}><Route element={<RequireRole allowedRoles={['USER']} />}><Route element={<UserLayout />}><Route path="/profile" element={<ProfilePage />} /><Route path="/stores" element={<StoresPage />} /><Route path="/stores/:id" element={<StoreDetailPage />} /><Route path="/stores/:storeId/games/:gameId" element={<StoreGameDetailPage />} /><Route path="/stores/:storeId/games/:gameId/select" element={<SelectionPage />} /><Route path="/orders/confirm" element={<OrderConfirmPage />} /><Route path="/orders" element={<OrdersPage />} /><Route path="/orders/:orderId" element={<OrderDetailPage />} /></Route></Route><Route element={<RequireRole allowedRoles={['STORE_STAFF']} />}><Route path="/staff/orders" element={<StaffOrdersPage />} /></Route><Route element={<RequireRole allowedRoles={['PLATFORM_ADMIN']} />}><Route element={<AdminLayout />}><Route path="/admin/stores" element={<AdminStoresPage />} /><Route path="/admin/stores/:id" element={<AdminStoreDetailPage />} /><Route path="/admin/staff-users" element={<StaffUsersPage />} /><Route path="/admin/games" element={<AdminGamesPage />} /><Route path="/admin/games/:id" element={<AdminGameDetailPage />} /></Route></Route><Route element={<RequireRole allowedRoles={['STORE_STAFF','PLATFORM_ADMIN']} />}><Route path="/staff/store" element={<StaffStorePage />} /></Route></Route><Route path="*" element={<Navigate to="/" replace />} /></Routes></Layout.Content></Layout>;
}
createRoot(document.getElementById('root')!).render(<StrictMode><ConfigProvider><QueryClientProvider client={queryClient}><BrowserRouter><App /></BrowserRouter></QueryClientProvider></ConfigProvider></StrictMode>);
