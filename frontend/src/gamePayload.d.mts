import type { CreateGameRequest, GameRuleConfig, GameRuleType, UpdateGameRequest } from './types';
export interface GameFormValues { name: string; code?: string; description?: string; unitPrice: number; ruleConfig: GameRuleConfig; }
export function buildCreateGameRequest(values: GameFormValues): CreateGameRequest;
export function buildUpdateGameRequest(values: GameFormValues, ruleType?: GameRuleType): UpdateGameRequest;
