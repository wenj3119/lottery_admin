export const adminNavigation = [{ to: '/admin/stores', label: '门店管理' }, { to: '/admin/staff-users', label: '员工管理' }, { to: '/admin/games', label: '数字项目' }];
export function adminNavigationForRole(role) { return role === 'PLATFORM_ADMIN' ? adminNavigation : []; }
