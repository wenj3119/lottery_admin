import { Tag } from 'antd';
import type { OrderStatus, PaymentStatus } from '../types';

export const orderStatusLabels: Record<OrderStatus, string> = { CREATED: '待接单', ACCEPTED: '已接单', REJECTED: '已拒绝', MOCK_PAYMENT_PENDING: '等待用户模拟付款', MOCK_PAYMENT_SUBMITTED: '待确认模拟付款', MOCK_PAYMENT_CONFIRMED: '待开始处理', PROCESSING: '待上传模拟凭证', VOUCHER_UPLOADED: '待进入线下确认', OFFLINE_CONFIRMATION_PENDING: '待完成', COMPLETED: '已完成', CANCELLED: '已取消' };
export const paymentStatusLabels: Record<PaymentStatus, string> = { NOT_REQUIRED: '无需模拟付款', MOCK_PAYMENT_PENDING: '等待模拟付款', MOCK_PAYMENT_SUBMITTED: '已提交模拟付款', MOCK_PAYMENT_CONFIRMED: '模拟付款已确认' };
export function OrderStatusTag({ status }: { status: OrderStatus }) { return <Tag color={status === 'CREATED' ? 'blue' : status === 'PROCESSING' ? 'green' : status === 'REJECTED' || status === 'CANCELLED' ? 'default' : 'gold'}>{orderStatusLabels[status]}</Tag>; }
export function PaymentStatusTag({ status }: { status: PaymentStatus }) { return <Tag>{paymentStatusLabels[status]}</Tag>; }
