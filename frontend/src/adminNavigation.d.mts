import type { UserRole } from './types';
export const adminNavigation: readonly [{ readonly to: '/admin/stores'; readonly label: '门店管理' }, { readonly to: '/admin/staff-users'; readonly label: '员工管理' }, { readonly to: '/admin/games'; readonly label: '数字项目' }];
export function adminNavigationForRole(role: UserRole): typeof adminNavigation | readonly [];
