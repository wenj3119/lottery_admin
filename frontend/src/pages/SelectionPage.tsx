import { Alert, Button, Card, Divider, Result, Space, Typography, message } from 'antd';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { apiClient } from '../api/apiClient';
import type { ApiEnvelope, Game, SelectionDraft, SelectionPreviewResponse } from '../types';
import { RuleDrivenNumberSelector } from '../features/selection/RuleDrivenNumberSelector';
import { SelectionSummary } from '../features/selection/SelectionSummary';
import { calculateEstimatedAmount, createEmptyDraft, isDraftComplete } from '../features/selection/selectionUtils';
import { useOrderDraftStore } from '../stores/orderDraftStore';
import { routes } from '../router/routes';

export function SelectionPage() { const { storeId, gameId } = useParams(); const navigate = useNavigate(); const saveOrderDraft = useOrderDraftStore((state) => state.setDraft); const [game, setGame] = useState<Game>(); const [draft, setDraft] = useState<SelectionDraft>(); const [preview, setPreview] = useState<SelectionPreviewResponse>(); const [error, setError] = useState(false);
  useEffect(() => { if (!storeId || !gameId) return; void apiClient.get<ApiEnvelope<Game>>(`/stores/${storeId}/games/${gameId}`).then((response) => { setGame(response.data.data); setDraft(createEmptyDraft(response.data.data.ruleConfig)); }).catch(() => setError(true)); }, [storeId, gameId]);
  if (!storeId || !gameId) return <Result status="error" title="选号参数无效" subTitle="缺少门店或项目标识" />;
  if (error) return <Result status="error" title="项目加载失败" subTitle="请返回项目详情后重试" />;
  if (!game || !draft) return <Card loading />;
  const complete = isDraftComplete(game.ruleConfig, draft);
  const validate = async () => { if (!complete) { message.warning('请先完成所有分组'); return; } try { const response = await apiClient.post<ApiEnvelope<SelectionPreviewResponse>>(`/stores/${storeId}/games/${gameId}/selection/preview`, { sets: draft.sets.map((set) => ({ groups: set.groups })), multiple: draft.multiple }); setPreview(response.data.data); message.success('选号校验成功'); } catch { setPreview(undefined); } };
  const goConfirm = () => { if (!preview) return; saveOrderDraft({ storeId, gameId, gameName: game.name, ruleConfig: game.ruleConfig, selection: draft, preview, idempotencyKey: crypto.randomUUID() }); navigate('/orders/confirm'); };
  return <Space direction="vertical" size="large" className="selection-page"><Card><Link to={routes.game(storeId, gameId)}>返回项目详情</Link><Typography.Title level={2}>{game.name}</Typography.Title><Typography.Paragraph>{game.description}</Typography.Paragraph><Typography.Text>模拟单价：¥{game.unitPrice.toFixed(2)}</Typography.Text><Divider /><RuleDrivenNumberSelector ruleConfig={game.ruleConfig} value={draft} onChange={(next) => { setDraft(next); setPreview(undefined); }} /></Card><SelectionSummary ruleConfig={game.ruleConfig} draft={draft} /><Card title="模拟金额"><Typography.Paragraph>前端估算：¥{calculateEstimatedAmount(draft, game.unitPrice).toFixed(2)}</Typography.Paragraph>{preview && <Alert type="success" message="选号校验成功" description={`后端确认：${preview.quantity} 组 × ${preview.multiple} 倍，模拟金额 ¥${preview.totalAmount.toFixed(2)}。`} />}<Space><Button type="primary" disabled={!complete} onClick={() => void validate()}>验证选号并预览模拟金额</Button><Button type="primary" disabled={!preview} onClick={goConfirm}>下一步：确认模拟订单</Button></Space></Card></Space>;
}
