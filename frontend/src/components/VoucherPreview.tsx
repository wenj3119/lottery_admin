import { Card, Image, Typography, message } from 'antd';
import { useEffect, useState } from 'react';
import { apiClient } from '../api/apiClient';
import type { OrderVoucher } from '../types';
export function VoucherPreview({ voucher }: { voucher: OrderVoucher }) { const [src, setSrc] = useState<string>(); useEffect(() => { let objectUrl: string | undefined; void apiClient.get<Blob>(voucher.contentUrl, { responseType: 'blob' }).then((response) => { objectUrl = URL.createObjectURL(response.data); setSrc(objectUrl); }).catch(() => message.error('模拟凭证加载失败')); return () => { if (objectUrl) URL.revokeObjectURL(objectUrl); }; }, [voucher.contentUrl]); return <Card title="模拟凭证预览">{src && <Image src={src} alt="模拟凭证（带 DEMO 水印）" style={{ maxWidth: '100%', maxHeight: 420 }} />}<Typography.Paragraph type="secondary">系统已自动添加 DEMO 水印，仅用于技术演示。</Typography.Paragraph></Card>; }
