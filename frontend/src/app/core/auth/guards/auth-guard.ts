import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../services/auth';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  if (state.url.startsWith('/admin')) {
    return router.createUrlTree(['/auth/admin/login'], {
      queryParams: { returnUrl: state.url },
    });
  }

  if (state.url.startsWith('/agent')) {
    return router.createUrlTree(['/auth/agent/login'], {
      queryParams: { returnUrl: state.url },
    });
  }

  return router.createUrlTree(['/auth/client/login'], {
    queryParams: { returnUrl: state.url },
  });
};