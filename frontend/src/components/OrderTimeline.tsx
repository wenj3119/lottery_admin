import { Timeline } from 'antd';
import type { OrderTimelineItem } from '../types';
import { orderStatusLabels } from './OrderStatusTag';
export function OrderTimeline({ items }: { items: OrderTimelineItem[] }) { return <Timeline items={items.map((item) => ({ children: `${orderStatusLabels[item.beforeStatus]} → ${orderStatusLabels[item.afterStatus]}（${new Date(item.createdAt).toLocaleString()}）` }))} />; }
