import { Injectable } from '@angular/core';
import { AuthUser } from '../models/user';
import { STORAGE_KEYS } from '../../utils/constants';

@Injectable({
  providedIn: 'root',
})
export class TokenService {
  private isBrowser(): boolean {
    return typeof window !== 'undefined' && typeof localStorage !== 'undefined';
  }

  saveToken(token: string): void {
    if (!this.isBrowser()) return;
    localStorage.setItem(STORAGE_KEYS.TOKEN, token);
  }

  getToken(): string | null {
    if (!this.isBrowser()) return null;
    return localStorage.getItem(STORAGE_KEYS.TOKEN);
  }

  removeToken(): void {
    if (!this.isBrowser()) return;
    localStorage.removeItem(STORAGE_KEYS.TOKEN);
  }

  saveUser(user: AuthUser): void {
    if (!this.isBrowser()) return;
    localStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(user));
  }

  getUser(): AuthUser | null {
    if (!this.isBrowser()) return null;

    const rawUser = localStorage.getItem(STORAGE_KEYS.USER);

    if (!rawUser) {
      return null;
    }

    try {
      return JSON.parse(rawUser) as AuthUser;
    } catch {
      this.removeUser();
      return null;
    }
  }

  removeUser(): void {
    if (!this.isBrowser()) return;
    localStorage.removeItem(STORAGE_KEYS.USER);
  }

  clear(): void {
    this.removeToken();
    this.removeUser();
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  decodeTokenPayload(token: string): any | null {
    try {
      const payload = token.split('.')[1];

      if (!payload) {
        return null;
      }

      const normalizedPayload = payload.replace(/-/g, '+').replace(/_/g, '/');
      const decodedPayload = atob(normalizedPayload);

      return JSON.parse(decodedPayload);
    } catch {
      return null;
    }
  }
  
}