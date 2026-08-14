import { Alert, Button, Card, Form, Input, Typography, message } from 'antd';
import { Link, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { apiClient } from '../api/apiClient';
import type { ApiEnvelope } from '../types';
import { errorCode, errorMessage } from '../api/errorMessage';
import { passwordRules, phoneRules, usernameRules } from '../validation/userValidation';

export function RegisterPage() {
  const navigate = useNavigate();
  const [form] = Form.useForm();
  const [submitting, setSubmitting] = useState(false);
  async function submit(values: { username: string; phone: string; nickname?: string; password: string }) {
    setSubmitting(true);
    try {
      await apiClient.post<ApiEnvelope<null>>('/auth/register', values);
      message.success('注册成功，请登录');
      navigate('/login');
    } catch (error: unknown) {
      const code = errorCode(error);
      if (code === 'USER_USERNAME_ALREADY_EXISTS') form.setFields([{ name: 'username', errors: ['该用户名已存在'] }]);
      if (code === 'USER_PHONE_ALREADY_EXISTS') form.setFields([{ name: 'phone', errors: ['该手机号已被使用'] }]);
      message.error(errorMessage(error, '注册失败'));
    } finally {
      setSubmitting(false);
    }
  }
  return <Card className="auth-card"><Typography.Title level={2}>注册 Demo 账号</Typography.Title><Alert type="warning" showIcon message="仅能注册普通 USER 账号" className="auth-alert" /><Form form={form} layout="vertical" onFinish={submit}><Form.Item label="用户名" name="username" rules={usernameRules} validateTrigger="onBlur"><Input autoComplete="username" /></Form.Item><Form.Item label="手机号" name="phone" rules={phoneRules} validateTrigger="onBlur"><Input /></Form.Item><Form.Item label="昵称" name="nickname"><Input maxLength={80} /></Form.Item><Form.Item label="密码" name="password" rules={passwordRules} validateTrigger="onBlur"><Input.Password autoComplete="new-password" /></Form.Item><Form.Item label="确认密码" name="confirmPassword" dependencies={['password']} rules={[{ required: true, message: '请再次输入密码' }, ({ getFieldValue }) => ({ validator(_, value) { return !value || getFieldValue('password') === value ? Promise.resolve() : Promise.reject(new Error('两次密码不一致')); } })]}><Input.Password autoComplete="new-password" /></Form.Item><Button type="primary" htmlType="submit" block loading={submitting}>注册</Button></Form><div className="auth-link">已有账号？<Link to="/login">返回登录</Link></div></Card>;
}
