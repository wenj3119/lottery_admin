export const usernameRules = [
  { required: true, message: '请输入用户名' },
  { min: 3, max: 50, message: '用户名长度必须为 3-50 位' },
  { pattern: /^[A-Za-z0-9_]+$/, message: '用户名只能包含字母、数字和下划线' },
];

export const phoneRules = [
  { required: true, message: '请输入手机号' },
  { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' },
];

export const passwordRules = [
  { required: true, message: '请输入密码' },
  { min: 8, max: 72, message: '密码长度必须为 8-72 位' },
  { pattern: /^(?=.*[A-Za-z])(?=.*\d).+$/, message: '密码至少包含字母和数字' },
];
