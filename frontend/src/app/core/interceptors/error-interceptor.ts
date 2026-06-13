import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { TokenService } from '../auth/services/token';

export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const router = inject(Router);
  const tokenService = inject(TokenService);

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const currentUrl = router.url;
      const token = tokenService.getToken();
      const user = tokenService.getUser();

      const isAuthRequest =
        request.url.includes('/auth/login') ||
        request.url.includes('/auth/client/register') ||
        request.url.includes('/auth/register');

      /*
       * Very important:
       * If login fails with 401, do not redirect.
       * Let login-admin/login-agent/login-client show:
       * "Email ou mot de passe incorrect."
       */
      if (isAuthRequest) {
        return throwError(() => error);
      }

      /*
       * 403 = logged in but not allowed
       */
      if (error.status === 403) {
        router.navigateByUrl('/unauthorized');
        return throwError(() => error);
      }

      /*
       * 401 while already having token/user:
       * token may be invalid, expired, or backend rejected access.
       */
      if (error.status === 401 && token && user) {
        tokenService.clear();
        router.navigateByUrl('/auth/client/login');
        return throwError(() => error);
      }

      /*
       * 401 without token/user:
       * user is not logged in.
       */
      if (error.status === 401) {
        tokenService.clear();

        if (currentUrl.startsWith('/admin')) {
          router.navigateByUrl('/auth/admin/login');
        } else if (currentUrl.startsWith('/agent')) {
          router.navigateByUrl('/auth/agent/login');
        } else if (currentUrl.startsWith('/client')) {
          router.navigateByUrl('/auth/client/login');
        } else {
          router.navigateByUrl('/auth/client/login');
        }

        return throwError(() => error);
      }

      return throwError(() => error);
    })
  );
};