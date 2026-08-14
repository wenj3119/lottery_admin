import { Alert, Button, Card, Form, Input, Typography, message } from 'antd';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { apiClient } from '../api/apiClient';
import { useAuthStore } from '../stores/authStore';
import type { ApiEnvelope, AuthTokenResponse } from '../types';
import { errorMessage } from '../api/errorMessage';
import { AuthRestorationLoading, getDefaultRoute } from '../router/defaultRoute';

export function LoginPage() {
  const navigate = useNavigate(); const setSession = useAuthStore((state) => state.setSession); const status = useAuthStore((state) => state.authStatus); const currentUser = useAuthStore((state) => state.user); const [form] = Form.useForm();
  if (status === 'restoring') return <AuthRestorationLoading />;
  if (status === 'authenticated' && currentUser) return <Navigate to={getDefaultRoute(currentUser.role)} replace />;
  async function submit(values: { username: string; password: string }) { try { const response = await apiClient.post<ApiEnvelope<AuthTokenResponse>>('/auth/login', values); const session = response.data.data; setSession(session.user, session.accessToken, session.refreshToken); message.success('登录成功'); navigate(getDefaultRoute(session.user.role), { replace: true }); } catch (error: unknown) { message.error(errorMessage(error, '登录失败')); } }
  return <Card className="auth-card"><Typography.Title level={2}>登录 Demo 系统</Typography.Title><Alert type="warning" showIcon message="技术演示系统，不提供真实交易服务" className="auth-alert" /><Form form={form} layout="vertical" onFinish={submit}><Form.Item label="用户名" name="username" rules={[{ required: true, message: '请输入用户名' }]}><Input autoComplete="username" /></Form.Item><Form.Item label="密码" name="password" rules={[{ required: true, message: '请输入密码' }]}><Input.Password autoComplete="current-password" /></Form.Item><Button type="primary" htmlType="submit" block>登录</Button></Form><div className="auth-link">还没有账号？<Link to="/register">去注册</Link></div></Card>;
}
