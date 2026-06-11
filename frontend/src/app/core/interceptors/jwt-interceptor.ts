import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { TokenService } from '../auth/services/token';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const tokenService = inject(TokenService);
  const token = tokenService.getToken();

  const isPublicAuthRequest =
    request.url.includes('/api/auth/login') ||
    request.url.includes('/api/auth/register');

  if (!token || isPublicAuthRequest) {
    return next(request);
  }

  const authRequest = request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(authRequest);
};