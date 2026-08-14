import { apiClient } from './apiClient';
import type { ApiEnvelope, OrderDetail, OrderListItem, OrderOperationLog, OrderStatus, PageResponse, StaffOrderStats, StaffStore } from '../types';

export function getStaffStore() { return apiClient.get<ApiEnvelope<StaffStore>>('/staff/store'); }
export function listStaffOrders(view?: 'PENDING_ACTION', status?: OrderStatus, page = 0, size = 20) { return apiClient.get<ApiEnvelope<PageResponse<OrderListItem>>>('/staff/orders', { params: { view, status, page, size } }); }
export function getStaffOrderStats() { return apiClient.get<ApiEnvelope<StaffOrderStats>>('/staff/orders/stats'); }
export function getStaffOrder(id: string) { return apiClient.get<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}`); }
export function acceptOrder(id: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}/accept`); }
export function rejectOrder(id: string, reason: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}/reject`, { reason }); }
export function requestMockPayment(id: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}/request-mock-payment`); }
export function confirmMockPayment(id: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}/confirm-mock-payment`); }
export function startProcessing(id: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${id}/start-processing`); }
export function getStaffOperationLogs(id: string) { return apiClient.get<ApiEnvelope<OrderOperationLog[]>>(`/staff/orders/${id}/operation-logs`); }
