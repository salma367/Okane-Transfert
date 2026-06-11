import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'auth/client/login',
    pathMatch: 'full'
  },

  // New clean auth routes
  {
    path: 'auth/admin/login',
    loadComponent: () =>
      import('./auth/admin-auth/pages/login-admin.component').then(m => m.LoginAdminComponent)
  },
  {
    path: 'auth/agent/login',
    loadComponent: () =>
      import('./auth/agent-auth/pages/login-agent.component').then(m => m.LoginAgentComponent)
  },
  {
    path: 'auth/client/login',
    loadComponent: () =>
      import('./auth/client-auth/pages/login-client.component').then(m => m.LoginClientComponent)
  },
  {
    path: 'auth/client/signup',
    loadComponent: () =>
      import('./auth/client-auth/pages/signup-client.component').then(m => m.SignupClientComponent)
  },

  // Old routes kept as redirects so your old links do not break
  {
    path: 'login-admin',
    redirectTo: 'auth/admin/login',
    pathMatch: 'full'
  },
  {
    path: 'login-agent',
    redirectTo: 'auth/agent/login',
    pathMatch: 'full'
  },
  {
    path: 'login-client',
    redirectTo: 'auth/client/login',
    pathMatch: 'full'
  },
  {
    path: 'signup-client',
    redirectTo: 'auth/client/signup',
    pathMatch: 'full'
  },

  {
    path: 'admin',
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./admin/dashboard/pages/dashboard.page').then(m => m.DashboardPage)
      },
      {
        path: 'agencies',
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./admin/agencies/components/agency-list/agency-list.component').then(m => m.AgencyListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./admin/agencies/components/agency-form/agency-form.component').then(m => m.AgencyFormComponent)
          },
          {
            path: 'edit/:id',
            loadComponent: () =>
              import('./admin/agencies/components/agency-form/agency-form.component').then(m => m.AgencyFormComponent)
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./admin/agencies/components/agency-details/agency-details.component').then(m => m.AgencyDetailsComponent)
          }
        ]
      },
      {
        path: 'agents',
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./admin/agents/components/agent-list/agent-list.component').then(m => m.AgentListComponent)
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./admin/agents/components/agent-form/agent-form.component').then(m => m.AgentFormComponent)
          },
          {
            path: 'edit/:id',
            loadComponent: () =>
              import('./admin/agents/components/agent-form/agent-form.component').then(m => m.AgentFormComponent)
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./admin/agents/components/agent-details/agent-details.component').then(m => m.AgentDetailsComponent)
          }
        ]
      },
      {
        path: 'corridors',
        loadComponent: () =>
          import('./admin/corridors/pages/list.page').then(m => m.CorridorsListPage)
      },
      {
        path: 'currencies',
        loadComponent: () =>
          import('./admin/currencies/pages/list.page').then(m => m.CurrenciesListPage)
      },
      {
        path: 'rates',
        loadComponent: () =>
          import('./admin/rates/pages/list.page').then(m => m.RatesListPage)
      },
      {
        path: 'fees',
        loadComponent: () =>
          import('./admin/fees/pages/list.page').then(m => m.FeesListPage)
      },
      {
        path: 'reports',
        loadComponent: () =>
          import('./admin/reports/pages/list.page').then(m => m.ReportsListPage)
      },
      {
        path: 'audit',
        loadComponent: () =>
          import('./admin/audit/pages/list.page').then(m => m.AuditListPage)
      }
    ]
  },

  {
    path: 'agent',
    loadComponent: () =>
      import('./layouts/agent-layout/agent-layout.component').then(m => m.AgentLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./agent/dashboard/dashboard.page').then(m => m.AgentDashboardPage)
      },
      {
        path: 'transfers',
        children: [
          {
            path: 'create',
            loadComponent: () =>
              import('./agent/transfers/create/transfer-create.page').then(m => m.TransferCreatePage)
          },
          {
            path: 'receive',
            loadComponent: () =>
              import('./agent/transfers/receive/transfer-receive.page').then(m => m.TransferReceivePage)
          },
          {
            path: 'history',
            loadComponent: () =>
              import('./agent/transfers/history/transfer-history.page').then(m => m.TransferHistoryPage)
          }
        ]
      },
      {
        path: 'cash',
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./agent/cash/cash-management.component').then(m => m.CashManagementComponent)
          },
          {
            path: 'close',
            loadComponent: () =>
              import('./agent/cash/close-cash.component').then(m => m.CloseCashComponent)
          }
        ]
      }
    ]
  },

  {
    path: 'client',
    loadComponent: () =>
      import('./layouts/client-layout/client-layout.component').then(m => m.ClientLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./client/dashboard/dashboard.page').then(m => m.ClientDashboardPage)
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
      {
        path: 'notifications',
        loadComponent: () =>
          import('./client/notifications/notifications.page').then(m => m.NotificationsPage)
      },
      {
        path: 'profile',
        loadComponent: () =>
          import('./client/profile/edit-profile.component').then(m => m.EditProfileComponent)
      }
    ]
  },

  {
    path: '**',
    redirectTo: 'auth/client/login'
  }
];
