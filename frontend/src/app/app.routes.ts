import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { roleGuard } from './core/auth/role.guard';
import { AppShell } from './core/layout/app-shell';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    component: AppShell,
    canActivate: [authGuard],
    children: [
      {
        path: 'applications/new',
        canActivate: [roleGuard],
        data: { roles: ['REQUESTER'] },
        loadComponent: () => import('./features/applications/application-create/application-create').then((m) => m.ApplicationCreate),
      },
      {
        path: 'applications',
        pathMatch: 'full',
        loadComponent: () => import('./features/applications/application-list/application-list').then((m) => m.ApplicationList),
      },
      {
        path: 'applications/:id',
        loadComponent: () => import('./features/applications/application-details/application-details').then((m) => m.ApplicationDetails),
      },
      { path: '', pathMatch: 'full', redirectTo: 'applications' },
    ],
  },
  { path: '**', redirectTo: 'applications' },
];
