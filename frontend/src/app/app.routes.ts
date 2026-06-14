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
  loadComponent: () =>
    import('./layouts/admin-layout/admin-layout.component').then(m => m.AdminLayoutComponent),
  canActivate: [authRoleGuard(['ADMIN'])],
  canActivateChild: [authRoleChildGuard(['ADMIN'])],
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
      path: 'corridors/create',
      loadComponent: () =>
        import('./admin/corridors/pages/create.page').then(m => m.CorridorsCreatePage)
    },
    {
      path: 'currencies',
      loadComponent: () =>
        import('./admin/currencies/pages/list.page').then(m => m.CurrenciesListPage)
    },
    {
      path: 'currencies',
      loadComponent: () =>
        import('./admin/currencies/pages/list.page').then(m => m.CurrenciesListPage)
    },
    {
      path: 'currencies/create',
      loadComponent: () =>
        import('./admin/currencies/pages/create.page').then(m => m.CurrenciesCreatePage)
    },
    {
      path: 'currencies/:id/edit',
      loadComponent: () =>
        import('./admin/currencies/pages/edit.page').then(m => m.CurrenciesEditPage)
    },
    {
      path: 'rates',
      loadComponent: () =>
        import('./admin/rates/pages/list.page').then(m => m.RatesListPage)
    },
    {
      path: 'rates',
      loadComponent: () =>
        import('./admin/rates/pages/list.page').then(m => m.RatesListPage)
    },
    {
      path: 'rates/create',
      loadComponent: () =>
        import('./admin/rates/pages/create.page').then(m => m.RatesCreatePage)
    },
    {
      path: 'rates/:id/edit',
      loadComponent: () =>
        import('./admin/rates/pages/edit.page').then(m => m.RatesEditPage)
    },
    {
      path: 'fees',
      loadComponent: () =>
        import('./admin/fees/pages/list.page').then(m => m.FeesListPage)
    },
    {
      path: 'fees',
      loadComponent: () =>
        import('./admin/fees/pages/list.page').then(m => m.FeesListPage)
    },
    {
      path: 'fees/create',
      loadComponent: () =>
        import('./admin/fees/pages/create.page').then(m => m.FeesCreatePage)
    },
    {
      path: 'fees/:id/edit',
      loadComponent: () =>
        import('./admin/fees/pages/edit.page').then(m => m.FeesEditPage)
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
