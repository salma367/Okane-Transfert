import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'login-admin',
    loadComponent: () =>
      import('./auth/admin-auth/pages/login-admin.component').then(m => m.LoginAdminComponent)
  },
  {
    path: 'login-agent',
    loadComponent: () =>
      import('./auth/agent-auth/pages/login-agent.component').then(m => m.LoginAgentComponent)
  },
  {
    path: 'login-client',
    loadComponent: () =>
      import('./auth/client-auth/pages/login-client.component').then(m => m.LoginClientComponent)
  },
  {
    path: 'signup-client',
    loadComponent: () =>
      import('./auth/client-auth/pages/signup-client.component').then(m => m.SignupClientComponent)
  },
  {
    path: 'admin',
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () =>
          import('./admin/dashboard/pages/dashboard.page').then(m => m.DashboardPage)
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
  {
    path: 'agent',
    loadComponent: () =>
      import('./layouts/agent-layout/agent-layout.component').then(m => m.AgentLayoutComponent),
    children: [
      {
        path: '',
        pathMatch: 'full',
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
        pathMatch: 'full',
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
          },
          {
            path: 'create',
            loadComponent: () =>
              import('./client/transfers/create/transfer-create/transfer-create').then(m => m.TransferCreatePage)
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
  { path: '', redirectTo: 'login-client', pathMatch: 'full' }
];
