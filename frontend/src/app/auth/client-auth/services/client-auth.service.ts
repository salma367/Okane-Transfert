import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  AuthService,
  RegisterClientResponse,
} from '../../../core/auth/services/auth';

import {
  ClientRegisterRequest,
  LoginRequest,
} from '../../../core/auth/models/auth';

import { AuthUser } from '../../../core/auth/models/user';

@Injectable({
  providedIn: 'root',
})
export class ClientAuthService {
  private authService = inject(AuthService);

  login(request: LoginRequest): Observable<AuthUser> {
    return this.authService.login(request, 'CLIENT');
  }

  register(request: ClientRegisterRequest): Observable<RegisterClientResponse> {
    return this.authService.registerClient(request);
  }

  logout(): void {
    this.authService.logout();
  }
}