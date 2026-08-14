import { apiClient } from './apiClient';
import type { ApiEnvelope, CreateOrderResponse, OrderDetail, OrderListItem, OrderStatus, OrderTimelineItem, PageResponse, SelectionDraft } from '../types';

export function createOrder(storeId: string, gameId: string, selection: SelectionDraft, idempotencyKey: string) { return apiClient.post<ApiEnvelope<CreateOrderResponse>>('/orders', { storeId, gameId, selection: { sets: selection.sets.map((set) => ({ groups: set.groups })), multiple: selection.multiple } }, { headers: { 'Idempotency-Key': idempotencyKey } }); }
export function listOrders(status?: OrderStatus, page = 0, size = 20) { return apiClient.get<ApiEnvelope<PageResponse<OrderListItem>>>('/orders', { params: { status, page, size } }); }
export function getOrder(orderId: string) { return apiClient.get<ApiEnvelope<OrderDetail>>(`/orders/${orderId}`); }
export function cancelOrder(orderId: string, reason?: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/orders/${orderId}/cancel`, { reason }); }
export function submitMockPayment(orderId: string) { return apiClient.post<ApiEnvelope<OrderDetail>>(`/orders/${orderId}/submit-mock-payment`); }
export function getOrderTimeline(orderId: string) { return apiClient.get<ApiEnvelope<{ items: OrderTimelineItem[] }>>(`/orders/${orderId}/timeline`); }
