const NUMBER_GROUP = 'NUMBER_GROUP';
export function buildCreateGameRequest(values) { return { name: values.name, code: values.code ?? '', description: values.description, ruleType: NUMBER_GROUP, ruleConfig: values.ruleConfig, unitPrice: values.unitPrice }; }
export function buildUpdateGameRequest(values, ruleType) { return { name: values.name, description: values.description, ruleType: ruleType ?? NUMBER_GROUP, ruleConfig: values.ruleConfig, unitPrice: values.unitPrice }; }
