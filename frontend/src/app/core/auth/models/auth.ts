import { UserRole } from './user';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  id: number;

  /*
   * The backend now returns email instead of username.
   */
  email: string;

  role: UserRole | string;

  /*
   * Short-lived JWT used in Authorization header:
   * Authorization: Bearer <accessToken>
   */
  accessToken: string;

  /*
   * Long-lived token used only to get a new access token.
   */
  refreshToken: string;

  /*
   * Usually "Bearer".
   */
  tokenType: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface AuthTokensResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
}

export interface LogoutRequest {
  refreshToken: string;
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