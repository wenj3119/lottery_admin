import { Alert, Button, Card, Checkbox, Form, Input, InputNumber, Modal, Result, Space, Table, Tag, Typography, message } from 'antd';
import type { FormInstance, Rule } from 'antd/es/form';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { apiClient } from '../api/apiClient';
import { errorMessage, fieldErrors } from '../api/errorMessage';
import type { ApiEnvelope, CreateGameRequest, Game, GameDetail, GameRuleConfig, GameRuleType, NumberGroupRule, PageResponse, StoreGame, UpdateGameRequest } from '../types';
import { buildCreateGameRequest, buildUpdateGameRequest } from '../gamePayload.mjs';
import type { GameFormValues } from '../gamePayload.mjs';
import { routes } from '../router/routes';

const NUMBER_GROUP: GameRuleType = 'NUMBER_GROUP';
const MAX_GROUPS = 10;
const MAX_NUMBER = 999;
const MAX_SELECT_COUNT = 100;
const MAX_MULTIPLE = 100;

const emptyGroup = (code = 'A'): NumberGroupRule => ({ code, name: '数字分组', min: 1, max: 10, selectCount: 1, allowDuplicate: false });
const emptyRuleConfig = (): GameRuleConfig => ({ groups: [emptyGroup()], maxMultiple: 10 });

function backendFieldPath(path: string): Array<string | number> {
  return path.split('.').flatMap((part) => {
    const matches = [...part.matchAll(/([^[]+)|\[(\d+)\]/g)];
    return matches.map((match) => match[2] === undefined ? match[1] : Number(match[2]));
  });
}

function nextGroupCode(groups: NumberGroupRule[] = []): string {
  let index = groups.length + 1;
  let candidate = `G${index}`;
  const used = new Set(groups.map((group) => group?.code));
  while (used.has(candidate)) candidate = `G${++index}`;
  return candidate;
}

export function RuleBuilder({ form }: { form: FormInstance<GameFormValues> }) {
  const config = Form.useWatch(['ruleConfig'], form) as GameRuleConfig | undefined;
  const groups = config?.groups ?? [];
  const maxMultiple = config?.maxMultiple;
  const groupValue = (index: number): NumberGroupRule | undefined => form.getFieldValue(['ruleConfig', 'groups', index]);
  const codeRules = (): Rule[] => [
    { required: true, whitespace: true, message: '请输入分组 Code' },
    { max: 30, message: '分组 Code 不能超过 30 个字符' },
    { validator: async (_, value?: string) => {
      if (!value) return;
      const count = (form.getFieldValue(['ruleConfig', 'groups']) as NumberGroupRule[] | undefined)
        ?.filter((group) => group?.code === value).length ?? 0;
      if (count > 1) throw new Error('分组 Code 不能重复');
    } },
  ];
  return <Card size="small" title="NUMBER_GROUP 规则配置" className="rule-builder">
    <Form.List name={['ruleConfig', 'groups']} rules={[
      { validator: async (_, value?: NumberGroupRule[]) => {
        if (!value?.length) throw new Error('至少需要一个分组');
        if (value.length > MAX_GROUPS) throw new Error(`分组数量不能超过 ${MAX_GROUPS}`);
      } },
    ]}>
      {(fields, { add, remove }, { errors }) => <>
        {fields.map((field, index) => <Card key={field.key} size="small" title={`分组 ${index + 1}`} className="rule-group" extra={fields.length > 1 && <Button danger onClick={() => remove(field.name)}>删除</Button>}>
          <div className="rule-fields">
            <Form.Item name={[field.name, 'code']} label="Code" rules={codeRules()}><Input /></Form.Item>
            <Form.Item name={[field.name, 'name']} label="名称" rules={[{ required: true, whitespace: true, message: '请输入分组名称' }, { max: 50, message: '分组名称不能超过 50 个字符' }]}><Input /></Form.Item>
            <Form.Item name={[field.name, 'min']} label="最小值" rules={[{ required: true, message: '请输入最小值' }, { type: 'number', min: 0, message: '最小值不能小于 0' }]}><InputNumber precision={0} min={0} /></Form.Item>
            <Form.Item name={[field.name, 'max']} label="最大值" rules={[
              { required: true, message: '请输入最大值' },
              { type: 'number', max: MAX_NUMBER, message: `最大值不能大于 ${MAX_NUMBER}` },
              { validator: async (_, value?: number) => { const min = groupValue(index)?.min; if (value != null && min != null && value <= min) throw new Error('最大值必须大于最小值'); } },
            ]}><InputNumber precision={0} min={1} max={MAX_NUMBER} /></Form.Item>
            <Form.Item name={[field.name, 'selectCount']} label="选择数量" rules={[
              { required: true, message: '请输入选择数量' },
              { type: 'number', min: 1, max: MAX_SELECT_COUNT, message: `选择数量应为 1-${MAX_SELECT_COUNT}` },
              { validator: async (_, value?: number) => { const group = groupValue(index); if (value != null && group && !group.allowDuplicate && group.min != null && group.max != null && value > group.max - group.min + 1) throw new Error('不允许重复时，选择数量不能超过可选数字数量'); } },
            ]}><InputNumber precision={0} min={1} max={MAX_SELECT_COUNT} /></Form.Item>
            <Form.Item name={[field.name, 'allowDuplicate']} label="允许重复" valuePropName="checked"><Checkbox /></Form.Item>
          </div>
        </Card>)}
        <Space direction="vertical">
          <Button disabled={fields.length >= MAX_GROUPS} onClick={() => add(emptyGroup(nextGroupCode(form.getFieldValue(['ruleConfig', 'groups']))))}>添加分组</Button>
          <Form.ErrorList errors={errors} />
        </Space>
      </>}
    </Form.List>
    <Form.Item label="最大模拟倍数" name={['ruleConfig', 'maxMultiple']} rules={[
      { required: true, message: '请输入最大模拟倍数' },
      { type: 'number', min: 1, max: MAX_MULTIPLE, message: `最大模拟倍数应为 1-${MAX_MULTIPLE}` },
    ]}><InputNumber precision={0} min={1} max={MAX_MULTIPLE} /></Form.Item>
    {groups.length > 0 && maxMultiple != null && <Typography.Paragraph type="secondary">
      规则预览：{groups.map((group) => `${group?.name ?? ''}：${group?.min ?? '-'}-${group?.max ?? '-'} 选 ${group?.selectCount ?? '-'} 个${group?.allowDuplicate ? '，允许重复' : '，不允许重复'}`).join('；')}；最大模拟倍数：{maxMultiple}
    </Typography.Paragraph>}
  </Card>;
}

function GameForm({ initial, onDone }: { initial?: Game; onDone: (value: CreateGameRequest | UpdateGameRequest) => Promise<void> }) {
  const [form] = Form.useForm<GameFormValues>();
  const [submitting, setSubmitting] = useState(false);
  const initialValues: GameFormValues = {
    name: initial?.name ?? '',
    code: initial?.code ?? '',
    description: initial?.description,
    unitPrice: initial?.unitPrice ?? 2,
    ruleConfig: initial?.ruleConfig ?? emptyRuleConfig(),
  };
  const submit = async (values: GameFormValues) => {
    setSubmitting(true);
    try {
      const payload = initial ? buildUpdateGameRequest(values, initial.ruleType) : buildCreateGameRequest(values);
      await onDone(payload);
      if (!initial) form.resetFields();
    } catch (error) {
      const errors = fieldErrors(error);
      const fields = Object.entries(errors)
        .filter(([name]) => name !== 'ruleType')
        .map(([name, errorsForField]) => ({ name: backendFieldPath(name), errors: [errorsForField] }));
      if (fields.length) (form as FormInstance).setFields(fields);
      const firstError = Object.values(errors)[0];
      message.error(firstError ? `${errorMessage(error, '项目保存失败')}：${firstError}` : errorMessage(error, '项目保存失败，请稍后重试'));
    } finally {
      setSubmitting(false);
    }
  };
  return <Form form={form} layout="vertical" initialValues={initialValues} onFinish={(values) => void submit(values)}>
    <Form.Item label="名称" name="name" rules={[{ required: true, whitespace: true, message: '请输入项目名称' }, { max: 120, message: '项目名称不能超过 120 个字符' }]}><Input maxLength={120} /></Form.Item>
    <Form.Item label="Code" name="code" rules={initial ? [] : [{ required: true, whitespace: true, message: '请输入项目 Code' }, { pattern: /^[A-Za-z0-9_-]+$/, message: '仅允许字母、数字、-、_' }, { max: 40, message: '项目 Code 不能超过 40 个字符' }]}><Input disabled={Boolean(initial)} maxLength={40} /></Form.Item>
    <Form.Item label="描述" name="description"><Input.TextArea maxLength={2000} /></Form.Item>
    <Form.Item label="规则类型"><Input value={NUMBER_GROUP} disabled /></Form.Item>
    <Form.Item label="模拟单价" name="unitPrice" rules={[{ required: true, message: '请输入模拟单价' }, { type: 'number', min: 0.01, message: '模拟单价不能小于 0.01' }]}><InputNumber min={0.01} precision={2} /></Form.Item>
    <RuleBuilder form={form} />
    <Button type="primary" htmlType="submit" loading={submitting}>保存</Button>
  </Form>;
}

function ruleSummary(rule: GameRuleConfig) { return rule.groups.map((group) => `${group.name} ${group.min}-${group.max} 选${group.selectCount}${group.allowDuplicate ? '可重复' : '不可重复'}`).join('；'); }

export function AdminGamesPage() {
  const [data, setData] = useState<PageResponse<Game>>();
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();
  const load = async () => { try { const response = await apiClient.get<ApiEnvelope<PageResponse<Game>>>('/admin/games'); setData(response.data.data); } catch (error) { message.error(errorMessage(error, '项目列表加载失败')); } };
  useEffect(() => { void load(); }, []);
  return <Card><div className="page-heading"><Typography.Title level={2}>数字项目</Typography.Title><Button type="primary" onClick={() => setOpen(true)}>新增项目</Button></div><Table rowKey="id" dataSource={data?.content} pagination={{ total: data?.totalElements }} columns={[{ title: '名称', dataIndex: 'name' }, { title: 'Code', dataIndex: 'code' }, { title: '规则类型', dataIndex: 'ruleType' }, { title: '模拟单价', dataIndex: 'unitPrice', render: (value: number) => `¥${value}` }, { title: '状态', dataIndex: 'status', render: (value: string) => <Tag color={value === 'ENABLED' ? 'green' : 'default'}>{value === 'ENABLED' ? '已启用' : '已禁用（默认）'}</Tag> }, { title: '操作', render: (_: unknown, row: Game) => <Button onClick={() => navigate(`/admin/games/${row.id}`)}>查看</Button> }]} />
    <Modal open={open} title="新增数字项目" footer={null} width={850} destroyOnClose onCancel={() => setOpen(false)}><GameForm onDone={async (value) => { await apiClient.post('/admin/games', value); message.success('项目已创建，当前为禁用状态'); setOpen(false); await load(); }} /></Modal>
  </Card>;
}

export function AdminGameDetailPage() {
  const { id } = useParams();
  const [data, setData] = useState<GameDetail>();
  const [stores, setStores] = useState<StoreGame[]>([]);
  const [bindOpen, setBindOpen] = useState(false);
  const load = async () => { try { const response = await apiClient.get<ApiEnvelope<GameDetail>>(`/admin/games/${id}`); setData(response.data.data); } catch (error) { message.error(errorMessage(error, '项目详情加载失败')); } };
  const loadStores = async () => { try { const response = await apiClient.get<ApiEnvelope<PageResponse<StoreGame>>>(`/admin/games/${id}/stores`); setStores(response.data.data.content); } catch (error) { message.error(errorMessage(error, '绑定门店加载失败')); } };
  useEffect(() => { void load(); void loadStores(); }, [id]);
  const save = async (value: CreateGameRequest | UpdateGameRequest) => { await apiClient.put(`/admin/games/${id}`, value); message.success('项目已更新'); await load(); };
  const toggle = async () => { try { await apiClient.put(`/admin/games/${id}/status`, { status: data?.status === 'ENABLED' ? 'DISABLED' : 'ENABLED' }); message.success('状态已更新'); await load(); } catch (error) { message.error(errorMessage(error, '状态更新失败')); } };
  return <Card><Link to="/admin/games">返回项目列表</Link><Typography.Title level={2}>{data?.name}</Typography.Title>{data && <><Space><Tag color={data.status === 'ENABLED' ? 'green' : 'default'}>{data.status === 'ENABLED' ? '已启用' : '已禁用'}</Tag><Button onClick={() => void toggle()}>{data.status === 'ENABLED' ? '禁用' : '启用'}</Button></Space>{data.status === 'DISABLED' && <Alert className="game-status-alert" type="info" showIcon message="当前项目为禁用状态；确认规则和门店绑定后可手工启用。" />}<Typography.Paragraph>模拟单价：¥{data.unitPrice}；绑定门店：{data.enabledStoreCount}/{data.storeCount}</Typography.Paragraph><GameForm initial={data} onDone={save} /></>}
    <Space><Typography.Title level={3}>绑定门店</Typography.Title><Button onClick={() => setBindOpen(true)}>绑定</Button></Space><Table rowKey="relationId" dataSource={stores} columns={[{ title: '门店', dataIndex: 'storeId' }, { title: '项目状态', dataIndex: 'gameStatus' }, { title: '关系状态', dataIndex: 'storeGameStatus' }, { title: '操作', render: (_: unknown, row: StoreGame) => <Button onClick={async () => { try { await apiClient.delete(`/admin/stores/${row.storeId}/games/${id}`); message.success('已解绑'); await loadStores(); } catch (error) { message.error(errorMessage(error, '解绑失败')); } }}>解绑</Button> }]} />
    <Modal open={bindOpen} title="绑定门店" footer={null} destroyOnClose onCancel={() => setBindOpen(false)}><Form onFinish={async (value: { storeId: string }) => { try { await apiClient.post(`/admin/stores/${value.storeId}/games`, { gameId: id }); message.success('绑定成功'); setBindOpen(false); await loadStores(); } catch (error) { message.error(errorMessage(error, '绑定失败')); } }}><Form.Item name="storeId" label="门店 ID" rules={[{ required: true, message: '请输入门店 ID' }]}><Input /></Form.Item><Button type="primary" htmlType="submit">绑定</Button></Form></Modal>
  </Card>;
}

export function StoreGameDetailPage() {
  const { storeId, gameId } = useParams();
  const [data, setData] = useState<Game>();
  const [error, setError] = useState(false);
  const navigate = useNavigate();
  useEffect(() => { if (!storeId || !gameId) return; void apiClient.get<ApiEnvelope<Game>>(`/stores/${storeId}/games/${gameId}`).then((response) => setData(response.data.data)).catch(() => setError(true)); }, [storeId, gameId]);
  if (!storeId || !gameId) return <Result status="error" title="项目参数无效" subTitle="缺少门店或项目标识" />;
  if (error) return <Result status="error" title="项目加载失败" subTitle="请返回门店后重试" />;
  return <Card><Link to={`/stores/${storeId}`}>返回门店</Link><Typography.Title level={2}>{data?.name}</Typography.Title>{data && <><Typography.Paragraph>Code：{data.code}</Typography.Paragraph><Typography.Paragraph>{data.description}</Typography.Paragraph><Typography.Paragraph>模拟单价：¥{data.unitPrice.toFixed(2)}</Typography.Paragraph><Typography.Paragraph>规则：{ruleSummary(data.ruleConfig)}；最大模拟倍数：{data.ruleConfig.maxMultiple}</Typography.Paragraph><Button type="primary" onClick={() => navigate(routes.selection(storeId, gameId))}>开始选号</Button></>}</Card>;
}
