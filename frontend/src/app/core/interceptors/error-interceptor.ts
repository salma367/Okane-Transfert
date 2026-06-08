import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../auth/services/auth';

export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const isAuthLoginRequest =
        request.url.includes('/api/auth/login') ||
        request.url.includes('/api/auth/register');

      // Do not auto-redirect on login/register errors.
      // Let the login/register component show the error message.
      if (isAuthLoginRequest) {
        return throwError(() => error);
      }

      if (error.status === 401) {
        authService.logout(false);

        const currentUrl = router.url;

        if (
          currentUrl.startsWith('/auth/admin') ||
          currentUrl.startsWith('/login-admin') ||
          currentUrl.startsWith('/admin')
        ) {
          router.navigateByUrl('/auth/admin/login');
        } else if (
          currentUrl.startsWith('/auth/agent') ||
          currentUrl.startsWith('/login-agent') ||
          currentUrl.startsWith('/agent')
        ) {
          router.navigateByUrl('/auth/agent/login');
        } else {
          router.navigateByUrl('/auth/client/login');
        }
      }

      return throwError(() => error);
    })
  );
};