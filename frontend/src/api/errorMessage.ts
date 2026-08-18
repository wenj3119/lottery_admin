export function errorMessage(error: unknown, fallback: string): string {
  const response = (error as { response?: { data?: { message?: string } } }).response;
  return response?.data?.message ?? fallback;
}

export function errorCode(error: unknown): string | undefined {
  const response = (error as { response?: { data?: { code?: string } } }).response;
  return response?.data?.code;
}

export function fieldErrors(error: unknown): Record<string, string> {
  const response = (error as { response?: { data?: { data?: { fieldErrors?: Record<string, string> } } } }).response;
  return response?.data?.data?.fieldErrors ?? {};
}
