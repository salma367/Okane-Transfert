import { Routes } from '@angular/router';

import { authRoleGuard, authRoleChildGuard } from './core/auth/guards/auth-guard';

import { AdminLayoutComponent } from './layouts/admin-layout/admin-layout.component';
import { AgentLayoutComponent } from './layouts/agent-layout/agent-layout.component';
import { ClientLayoutComponent } from './layouts/client-layout/client-layout.component';

import { LoginAdminComponent } from './auth/admin-auth/pages/login-admin.component';
import { LoginAgentComponent } from './auth/agent-auth/pages/login-agent.component';
import { LoginClientComponent } from './auth/client-auth/pages/login-client.component';
import { SignupClientComponent } from './auth/client-auth/pages/signup-client.component';

import { DashboardPage as AdminDashboardPage } from './admin/dashboard/pages/dashboard.page';
import { AgentDashboardPage } from './agent/dashboard/dashboard.page';
import { ClientDashboardPage } from './client/dashboard/dashboard.page';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'auth/client/login',
    pathMatch: 'full',
  },

  // PUBLIC AUTH ROUTES
  {
    path: 'auth/admin/login',
    component: LoginAdminComponent,
  },
  {
    path: 'auth/agent/login',
    component: LoginAgentComponent,
  },
  {
    path: 'auth/client/login',
    component: LoginClientComponent,
  },
  {
    path: 'auth/client/signup',
    component: SignupClientComponent,
  },
  {
  path: 'auth/verify-email',
  loadComponent: () =>
    import('./auth/client-auth/pages/verify-email/verify-email.component')
      .then(m => m.VerifyEmailComponent),
},

  // ADMIN PROTECTED ROUTES
  {
  path: 'admin',
  component: AdminLayoutComponent,
  canActivate: [authRoleGuard(['ADMIN'])],
  canActivateChild: [authRoleChildGuard(['ADMIN'])],
  children: [
    {
      path: '',
      redirectTo: 'dashboard',
      pathMatch: 'full',
    },
    {
      path: 'dashboard',
      component: AdminDashboardPage,
    },
  ],
},

  // AGENT PROTECTED ROUTES
  {
    path: 'agent',
    component: AgentLayoutComponent,
    canActivate: [authRoleGuard(['AGENT'])],
    canActivateChild: [authRoleChildGuard(['AGENT'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        component: AgentDashboardPage,
      },
    ],
  },

  // CLIENT PROTECTED ROUTES
  {
    path: 'client',
    component: ClientLayoutComponent,
    canActivate: [authRoleGuard(['CLIENT'])],
    canActivateChild: [authRoleChildGuard(['CLIENT'])],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        component: ClientDashboardPage,
      },
    ],
  },

  // UNAUTHORIZED PAGE
  {
    path: 'unauthorized',
    loadComponent: () =>
      import('./shared/components/unauthorized/unauthorized.component')
        .then(m => m.UnauthorizedComponent),
  },

  // FALLBACK
  {
    path: '**',
    redirectTo: 'auth/client/login',
  },
];