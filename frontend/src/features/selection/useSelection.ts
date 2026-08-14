import { useState } from 'react';
import type { GameRuleConfig, SelectionDraft } from '../../types';
import { createEmptyDraft } from './selectionUtils';
export function useSelection(ruleConfig: GameRuleConfig) { const [draft, setDraft] = useState<SelectionDraft>(() => createEmptyDraft(ruleConfig)); return { draft, setDraft }; }
