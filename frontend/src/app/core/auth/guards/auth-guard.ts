import { inject } from '@angular/core';
import { CanActivateFn, CanActivateChildFn, Router } from '@angular/router';

type UserRole = 'ADMIN' | 'AGENT' | 'CLIENT';

// this function is a canActivate guard that checks if the user is authenticated and has one of the allowed roles to access a route. 
// It also handles redirection to the appropriate login page if the user is not authenticated, and redirects to an unauthorized page if the user is authenticated but does not have the required role.
export const authRoleGuard = (allowedRoles: UserRole[]): CanActivateFn => {
  return (route, state) => {
    return checkAccess(allowedRoles, state.url);
  };
};
// This guard can be used for routes that have child routes, ensuring that the role check is applied to all nested routes as well.
export const authRoleChildGuard = (allowedRoles: UserRole[]): CanActivateChildFn => {
  return (childRoute, state) => {
    return checkAccess(allowedRoles, state.url);
  };
};
 // This function centralizes the access checking logic for both canActivate and canActivateChild guards.
function checkAccess(allowedRoles: UserRole[], attemptedUrl: string) {
  const router = inject(Router);

  const token = localStorage.getItem('okane_token');
  const rawUser = localStorage.getItem('okane_user');

  let user: any = null;

  try {
    user = rawUser ? JSON.parse(rawUser) : null;
  } catch {
    user = null;
  }
 // for test to be deleted later
  console.log('========== AUTH GUARD ==========');
  console.log('ATTEMPTED URL:', attemptedUrl);
  console.log('TOKEN EXISTS:', !!token);
  console.log('RAW USER:', rawUser);
  console.log('USER:', user);
  console.log('ALLOWED ROLES:', allowedRoles);

  // Not logged in
  if (!token || !user) {
    console.log('DECISION: NOT LOGGED IN -> LOGIN');
    return redirectToCorrectLogin(router, attemptedUrl);
  }

  const role = normalizeRole(user.role);

  console.log('NORMALIZED ROLE:', role);

  // Logged in but role missing or wrong
  if (!role || !allowedRoles.includes(role)) {
    console.log('DECISION: WRONG ROLE -> UNAUTHORIZED');
    return router.createUrlTree(['/unauthorized']);// redirecting to a generic unauthorized page instead of login, since they are authenticated but just don't have access to this section
  }

  console.log('DECISION: ACCESS ALLOWED');
  return true;
}
//we use this function to centralize the logic of redirecting users to the correct login based in the URL theyattempted to access
//we also pass the URL as a query param so after login they can be redirected back to where they wanted to go
function redirectToCorrectLogin(router: Router, attemptedUrl: string) {
  if (attemptedUrl.startsWith('/admin')) {
    return router.createUrlTree(['/auth/admin/login'], {
      queryParams: { returnUrl: attemptedUrl },
    });
  }

  if (attemptedUrl.startsWith('/agent')) {
    return router.createUrlTree(['/auth/agent/login'], {
      queryParams: { returnUrl: attemptedUrl },
    });
  }

  return router.createUrlTree(['/auth/client/login'], {
    queryParams: { returnUrl: attemptedUrl },
  });
}
 //we strip any "ROLE_" prefix and uppercase the role to be more flexible with backend formats. If the role doesn't match expected values, we treat it as invalid.
function normalizeRole(role: any): UserRole | null {
  if (!role || typeof role !== 'string') {
    return null;
  }

  const cleaned = role.replace('ROLE_', '').toUpperCase();

  if (cleaned === 'ADMIN') return 'ADMIN';
  if (cleaned === 'AGENT') return 'AGENT';
  if (cleaned === 'CLIENT') return 'CLIENT';

  return null;
}