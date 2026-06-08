import { UserRole } from './user';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  id: number;
  username: string;
  role: UserRole | string;
  token: string;
}

export interface BaseUserRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  phoneNumber: string;
}

export interface ClientRegisterRequest extends BaseUserRequest {
  cin: string;
}

export interface ClientResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  cin: string;
  role?: UserRole | string;
  enabled?: boolean;
}

export interface UserResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  role: UserRole | string;
  enabled: boolean;
}