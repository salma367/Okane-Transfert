import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, map, tap } from 'rxjs';
import { Router } from '@angular/router';

import {
  API_BASE_URL,
  AUTH_ENDPOINTS,
  CLIENT_ENDPOINTS,
  LOGIN_ROUTES,
  ROUTES_BY_ROLE,
} from '../../utils/constants';

import {
  ClientRegisterRequest,
  ClientResponse,
  LoginRequest,
  LoginResponse,
} from '../models/auth';

import { AuthUser, UserRole } from '../models/user';
import { TokenService } from './token';

export interface RegisterClientResponse {
  message: string;
  client: ClientResponse;
}

export interface ApiMessageResponse {
  message: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private tokenService = inject(TokenService);

  private currentUserSubject = new BehaviorSubject<AuthUser | null>(
    this.tokenService.getUser()
  );

  currentUser$ = this.currentUserSubject.asObservable();

  get currentUserValue(): AuthUser | null {
    return this.currentUserSubject.value;
  }

  login(request: LoginRequest, expectedRole?: UserRole): Observable<AuthUser> {
    return this.http
      .post<LoginResponse>(`${API_BASE_URL}${AUTH_ENDPOINTS.LOGIN}`, request)
      .pipe(
        map((response) => this.normalizeLoginResponse(response)),
        tap(({ token, user }) => {
          if (expectedRole && user.role !== expectedRole) {
            throw new Error(
              `Access denied. This page is only for ${expectedRole}.`
            );
          }

          this.tokenService.saveToken(token);
          this.tokenService.saveUser(user);
          this.currentUserSubject.next(user);
        }),
        map(({ user }) => user)
      );
  }

  registerClient(
    request: ClientRegisterRequest
  ): Observable<RegisterClientResponse> {
    return this.http.post<RegisterClientResponse>(
      `${API_BASE_URL}${AUTH_ENDPOINTS.REGISTER}`,
      request
    );
  }

  verifyEmail(token: string): Observable<ApiMessageResponse> {
    return this.http.get<ApiMessageResponse>(
      `${API_BASE_URL}${AUTH_ENDPOINTS.VERIFY_EMAIL}?token=${encodeURIComponent(
        token
      )}`
    );
  }

  loadClientMe(): Observable<ClientResponse> {
    return this.http
      .get<ClientResponse>(`${API_BASE_URL}${CLIENT_ENDPOINTS.ME}`)
      .pipe(
        tap((client) => {
          const currentUser = this.currentUserValue;

          if (!currentUser) {
            return;
          }

          const updatedUser: AuthUser = {
            ...currentUser,
            email: client.email,
            firstName: client.firstName,
            lastName: client.lastName,
            phoneNumber: client.phoneNumber,
            cin: client.cin,
            enabled: client.enabled,
          };

          this.tokenService.saveUser(updatedUser);
          this.currentUserSubject.next(updatedUser);
        })
      );
  }

  logout(redirect = true): void {
    const role = this.currentUserValue?.role;

    this.tokenService.clear();
    this.currentUserSubject.next(null);

    if (redirect) {
      const loginUrl = role ? this.getLoginUrlByRole(role) : LOGIN_ROUTES.CLIENT;
      this.router.navigateByUrl(loginUrl);
    }
  }

  isAuthenticated(): boolean {
    return this.tokenService.isLoggedIn();
  }

  hasRole(role: UserRole): boolean {
    return this.currentUserValue?.role === role;
  }

  hasAnyRole(roles: UserRole[]): boolean {
    const currentRole = this.currentUserValue?.role;
    return !!currentRole && roles.includes(currentRole);
  }

  getDashboardUrlByRole(role: UserRole): string {
    return ROUTES_BY_ROLE[role];
  }

  getLoginUrlByRole(role: UserRole): string {
    return LOGIN_ROUTES[role];
  }

  private normalizeLoginResponse(response: LoginResponse): {
    token: string;
    user: AuthUser;
  } {
    if (!response.token) {
      throw new Error('No JWT token returned by backend.');
    }

    const role = this.normalizeRole(response.role);

    if (!role) {
      throw new Error('No valid role returned by backend.');
    }

    const user: AuthUser = {
      id: response.id,
      username: response.username,
      email: response.username,
      role,
    };

    return {
      token: response.token,
      user,
    };
  }

  private normalizeRole(role: unknown): UserRole | null {
    if (!role || typeof role !== 'string') {
      return null;
    }

    const cleanedRole = role.replace('ROLE_', '').toUpperCase();

    if (cleanedRole === 'ADMIN') return 'ADMIN';
    if (cleanedRole === 'AGENT') return 'AGENT';
    if (cleanedRole === 'CLIENT') return 'CLIENT';

    return null;
  }
}