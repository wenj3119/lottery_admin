import { Avatar, Button, Card, Descriptions, Form, Input, Space, Typography, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '../api/apiClient';
import { errorMessage } from '../api/errorMessage';
import { getCurrentUser, updateProfile, type UpdateProfileRequest } from '../api/users';
import { useAuthStore } from '../stores/authStore';
import type { User } from '../types';

const CURRENT_USER_QUERY_KEY = ['current-user'];

export function ProfilePage() {
  const [form] = Form.useForm<UpdateProfileRequest>();
  const queryClient = useQueryClient();
  const authUser = useAuthStore((state) => state.user);
  const setUser = useAuthStore((state) => state.setUser);
  const clear = useAuthStore((state) => state.clear);
  const navigate = useNavigate();
  const [isDirty, setIsDirty] = useState(false);
  const currentUserQuery = useQuery<User>({
    queryKey: CURRENT_USER_QUERY_KEY,
    queryFn: async () => (await getCurrentUser()).data.data,
  });
  const user = currentUserQuery.data ?? authUser;
  const avatarUrl = Form.useWatch('avatarUrl', form) ?? user?.avatarUrl ?? undefined;
  const updateProfileMutation = useMutation({
    mutationFn: (values: UpdateProfileRequest) => updateProfile(values).then((response) => response.data.data),
    onSuccess: (updatedUser) => {
      queryClient.setQueryData(CURRENT_USER_QUERY_KEY, updatedUser);
      queryClient.invalidateQueries({ queryKey: CURRENT_USER_QUERY_KEY, refetchType: 'none' });
      setUser(updatedUser);
      form.setFieldsValue({ nickname: updatedUser.nickname, avatarUrl: updatedUser.avatarUrl ?? '' });
      setIsDirty(false);
      message.success('资料保存成功');
    },
    onError: (error: unknown) => {
      message.error(errorMessage(error, '资料保存失败'));
    },
  });

  useEffect(() => {
    if (!currentUserQuery.data) return;
    setUser(currentUserQuery.data);
    form.setFieldsValue({ nickname: currentUserQuery.data.nickname, avatarUrl: currentUserQuery.data.avatarUrl ?? '' });
  }, [currentUserQuery.data, form, setUser]);

  function logout() {
    const refreshToken = useAuthStore.getState().getRefreshToken();
    if (refreshToken) void apiClient.post('/auth/logout', { refreshToken }).catch(() => undefined);
    clear();
    navigate('/login', { replace: true });
  }

  return <Card className="profile-card">
    <Typography.Title level={2}>个人资料</Typography.Title>
    <Space direction="vertical" align="center" size="middle" style={{ width: '100%', marginBottom: 24 }}>
      <Avatar size={80} src={avatarUrl}>
        {user?.username?.charAt(0)?.toUpperCase()}
      </Avatar>
      <Typography.Text type="secondary">头像预览</Typography.Text>
    </Space>
    <Descriptions bordered column={1}>
      <Descriptions.Item label="用户名">{user?.username}</Descriptions.Item>
      <Descriptions.Item label="手机号">{user?.phone}</Descriptions.Item>
      <Descriptions.Item label="角色">{user?.role}</Descriptions.Item>
      <Descriptions.Item label="状态">{user?.status}</Descriptions.Item>
    </Descriptions>
    <Form
      form={form}
      layout="vertical"
      onFinish={(values) => updateProfileMutation.mutate(values)}
      onValuesChange={() => setIsDirty(true)}
      className="profile-form"
    >
      <Form.Item label="昵称" name="nickname"><Input maxLength={80} /></Form.Item>
      <Form.Item label="头像 URL" name="avatarUrl"><Input maxLength={500} /></Form.Item>
      <Space>
        <Button type="primary" htmlType="submit" loading={updateProfileMutation.isPending} disabled={!isDirty || updateProfileMutation.isPending}>
          保存资料
        </Button>
        <Button onClick={logout}>退出登录</Button>
      </Space>
    </Form>
  </Card>;
}
