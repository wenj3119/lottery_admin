import type { GameRuleConfig, NumberGroupRule, SelectionDraft, SelectionGroup, SelectionSet } from '../../types';

export const MAX_SELECTION_SETS = 20;
export const createEmptySelectionSet = (ruleConfig: GameRuleConfig): SelectionSet => ({ id: crypto.randomUUID(), groups: ruleConfig.groups.map((group) => ({ code: group.code, numbers: [] })) });
export const createEmptyDraft = (ruleConfig: GameRuleConfig): SelectionDraft => ({ sets: [createEmptySelectionSet(ruleConfig)], multiple: 1 });
export const cloneSelectionSet = (set: SelectionSet): SelectionSet => ({ id: crypto.randomUUID(), groups: set.groups.map((group) => ({ code: group.code, numbers: [...group.numbers] })) });
export const range = (group: NumberGroupRule): number[] => Array.from({ length: group.max - group.min + 1 }, (_, index) => group.min + index);
export const isGroupComplete = (rule: NumberGroupRule, group: SelectionGroup): boolean => group.numbers.length === rule.selectCount;
export const isSelectionSetComplete = (ruleConfig: GameRuleConfig, set: SelectionSet): boolean => ruleConfig.groups.every((rule) => { const group = set.groups.find((item) => item.code === rule.code); return group ? isGroupComplete(rule, group) : false; });
export const isDraftComplete = (ruleConfig: GameRuleConfig, draft: SelectionDraft): boolean => draft.sets.length > 0 && draft.sets.every((set) => isSelectionSetComplete(ruleConfig, set));
export const randomizeGroup = (rule: NumberGroupRule): number[] => {
  if (rule.allowDuplicate) return Array.from({ length: rule.selectCount }, () => Math.floor(Math.random() * (rule.max - rule.min + 1)) + rule.min).sort((a, b) => a - b);
  const candidates = range(rule);
  for (let index = candidates.length - 1; index > 0; index -= 1) { const target = Math.floor(Math.random() * (index + 1)); [candidates[index], candidates[target]] = [candidates[target], candidates[index]]; }
  return candidates.slice(0, rule.selectCount).sort((a, b) => a - b);
};
export const calculateEstimatedAmount = (draft: SelectionDraft, unitPrice: number): number => Number((draft.sets.length * draft.multiple * unitPrice).toFixed(2));
export const formatNumber = (number: number, max: number): string => max >= 10 && max <= 99 ? String(number).padStart(2, '0') : String(number);
