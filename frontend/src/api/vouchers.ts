import { apiClient } from './apiClient';
import type { ApiEnvelope, OrderDetail, OrderVoucher } from '../types';
export function uploadVoucher(orderId: string, file: File, description?: string) { const form = new FormData(); form.append('file', file); if (description?.trim()) form.append('description', description.trim()); return apiClient.post<ApiEnvelope<OrderVoucher>>(`/staff/orders/${orderId}/voucher`, form, { headers: { 'Content-Type': undefined } }); }
export function getUserVoucher(orderId: string) { return apiClient.get<ApiEnvelope<OrderVoucher>>(`/orders/${orderId}/voucher`); }
export function getStaffVoucher(orderId: string) { return apiClient.get<ApiEnvelope<OrderVoucher>>(`/staff/orders/${orderId}/voucher`); }
export function markOfflineConfirmation(orderId: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${orderId}/offline-confirmation`); }
export function completeOrder(orderId: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/staff/orders/${orderId}/complete`); }
