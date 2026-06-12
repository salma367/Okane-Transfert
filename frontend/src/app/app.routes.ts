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
      {
        path: 'agencies',
        loadComponent: () => import('./admin/agencies/pages/list.page').then(m => m.AgenciesListPage)
      },
      {
        path: 'corridors',
        loadComponent: () => import('./admin/corridors/pages/list.page').then(m => m.CorridorsListPage)
      },
      {
        path: 'currencies',
        loadComponent: () => import('./admin/currencies/pages/list.page').then(m => m.CurrenciesListPage)
      },
      {
        path: 'rates',
        loadComponent: () => import('./admin/rates/pages/list.page').then(m => m.RatesListPage)
      },
      {
        path: 'fees',
        loadComponent: () => import('./admin/fees/pages/list.page').then(m => m.FeesListPage)
      },
      {
        path: 'reports',
        loadComponent: () => import('./admin/reports/pages/list.page').then(m => m.ReportsListPage)
      },
      {
        path: 'audit',
        loadComponent: () => import('./admin/audit/pages/list.page').then(m => m.AuditListPage)
      }
    ]
  },

  // CLIENTS MANAGEMENT (ADMIN/AGENT)
  {
    path: 'clients',
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./client/pages/clients-list.page').then(m => m.ClientsListPage)
      },
      {
        path: 'add',
        loadComponent: () =>
          import('./client/pages/client-add.page').then(m => m.ClientAddPage)
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./client/pages/client-profile.page').then(m => m.ClientProfilePage)
      },
      {
        path: ':id/edit',
        loadComponent: () =>
          import('./client/pages/client-edit.page').then(m => m.ClientEditPage)
      },
      {
        path: ':id/history',
        loadComponent: () =>
          import('./client/pages/client-history.page').then(m => m.ClientHistoryPage)
      }
    ]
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
      {
        path: 'profile',
        loadComponent: () =>
          import('./client/profile/edit-profile.component').then(m => m.EditProfileComponent)
      },
      {
        path: 'notifications',
        loadComponent: () =>
          import('./client/notifications/notifications.page').then(m => m.NotificationsPage)
      },
      {
        path: 'transfers',
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./client/transfers/list/transfer-list.page').then(m => m.TransferListPage)
          },
          {
            path: 'details',
            loadComponent: () =>
              import('./client/transfers/details/transfer-details.page').then(m => m.TransferDetailsPage)
          }
        ]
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
