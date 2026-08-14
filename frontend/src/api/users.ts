import type { ApiEnvelope, User } from '../types';
import { apiClient } from './apiClient';

export interface UpdateProfileRequest {
  nickname?: string;
  avatarUrl?: string;
}

export function getCurrentUser() {
  return apiClient.get<ApiEnvelope<User>>('/users/me');
}

export function updateProfile(values: UpdateProfileRequest) {
  return apiClient.put<ApiEnvelope<User>>('/users/me', values);
}
