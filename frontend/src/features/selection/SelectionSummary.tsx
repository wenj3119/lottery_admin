import { Card, Descriptions, Space, Tag, Typography } from 'antd';
import type { GameRuleConfig, SelectionDraft } from '../../types';
import { formatNumber } from './selectionUtils';

export function SelectionSummary({ ruleConfig, draft }: { ruleConfig: GameRuleConfig; draft: SelectionDraft }) { return <Card title="选号摘要" size="small"><Space direction="vertical" className="selection-summary">{draft.sets.map((set, index) => <Descriptions key={set.id} title={`第 ${index + 1} 组`} bordered size="small" column={1}>{ruleConfig.groups.map((rule) => <Descriptions.Item key={rule.code} label={`${rule.name} (${rule.code})`}><Typography.Text code>{set.groups.find((group) => group.code === rule.code)?.numbers.map((number) => formatNumber(number, rule.max)).join(' ') || '未选择'}</Typography.Text></Descriptions.Item>)}</Descriptions>)}<Tag>共 {draft.sets.length} 组，模拟倍数 {draft.multiple}</Tag></Space></Card>; }
