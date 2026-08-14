import { Button, Card, InputNumber, Space, Tag, Typography } from 'antd';
import { useState } from 'react';
import type { NumberGroupRule, SelectionGroup } from '../../types';
import { formatNumber, randomizeGroup, range } from './selectionUtils';

interface Props { rule: NumberGroupRule; value: SelectionGroup; onChange: (value: SelectionGroup) => void; disabled?: boolean; }
export function NumberGroupSelector({ rule, value, onChange, disabled }: Props) {
  const [inputValue, setInputValue] = useState<number | null>(null);
  const count = value.numbers.length; const full = count === rule.selectCount;
  const update = (numbers: number[]) => onChange({ code: rule.code, numbers: rule.allowDuplicate ? numbers : [...numbers].sort((a, b) => a - b) });
  const toggle = (number: number) => {
    if (rule.allowDuplicate) { if (full) return; update([...value.numbers, number]); return; }
    if (value.numbers.includes(number)) update(value.numbers.filter((item) => item !== number));
    else if (!full) update([...value.numbers, number]);
  };
  const removeOne = (number: number) => { const index = value.numbers.indexOf(number); if (index >= 0) update(value.numbers.filter((_, itemIndex) => itemIndex !== index)); };
  const addInput = (number: number | null) => { if (number !== null && Number.isInteger(number) && number >= rule.min && number <= rule.max && !full && (rule.allowDuplicate || !value.numbers.includes(number))) { update([...value.numbers, number]); setInputValue(null); } };
  const grid = rule.max - rule.min + 1 <= 100;
  return <Card size="small" title={`${rule.name} (${rule.code})`} extra={<Tag color={full ? 'success' : 'processing'}>{full ? '已完成' : `还需选择 ${rule.selectCount - count} 个`}</Tag>}>
    <Typography.Paragraph type="secondary">范围：{rule.min} - {rule.max}；请选择 {rule.selectCount} 个数字；{rule.allowDuplicate ? '允许重复' : '不允许重复'}</Typography.Paragraph>
    {grid ? <div className="number-grid">{range(rule).map((number) => { const selected = value.numbers.includes(number); return <Button key={number} type={selected ? 'primary' : 'default'} disabled={disabled || (full && !selected)} aria-pressed={selected} onClick={() => toggle(number)}>{formatNumber(number, rule.max)}{rule.allowDuplicate && selected ? ` × ${value.numbers.filter((item) => item === number).length}` : ''}</Button>; })}</div> : <Space wrap><InputNumber min={rule.min} max={rule.max} precision={0} value={inputValue} disabled={disabled || full} placeholder="输入数字" onChange={setInputValue} onPressEnter={() => addInput(inputValue)} /><Button disabled={disabled || full || inputValue === null} onClick={() => addInput(inputValue)}>添加</Button></Space>}
    <Space wrap className="selection-chips"><Typography.Text>已选：</Typography.Text>{value.numbers.map((number, index) => <Tag key={`${number}-${index}`} closable={!disabled} onClose={(event) => { event.preventDefault(); removeOne(number); }}>{formatNumber(number, rule.max)}</Tag>)}<Button size="small" disabled={disabled} onClick={() => update([])}>清空本组</Button><Button size="small" disabled={disabled} onClick={() => update(randomizeGroup(rule))}>随机本组</Button></Space>
  </Card>;
}
