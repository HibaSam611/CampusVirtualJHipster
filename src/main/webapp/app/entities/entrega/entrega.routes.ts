import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EntregaResolve from './route/entrega-routing-resolve.service';

const entregaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/entrega').then(m => m.Entrega),
    data: {
      defaultSort: `id,${ASC}`,
      // AÑADIR ESTO:
      pageTitle: 'campusVirtualMelitApp.entrega.home.title',
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/entrega-detail').then(m => m.EntregaDetail),
    resolve: {
      entrega: EntregaResolve,
    },
    data: {
      // AÑADIR ESTO:
      pageTitle: 'campusVirtualMelitApp.entrega.detail.title',
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/entrega-update').then(m => m.EntregaUpdate),
    resolve: {
      entrega: EntregaResolve,
    },
    data: {
      // AÑADIR ESTO:
      pageTitle: 'campusVirtualMelitApp.entrega.home.createOrEditLabel',
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/entrega-update').then(m => m.EntregaUpdate),
    resolve: {
      entrega: EntregaResolve,
    },
    data: {
      // AÑADIR ESTO:
      pageTitle: 'campusVirtualMelitApp.entrega.home.createOrEditLabel',
    },
    canActivate: [UserRouteAccessService],
  },
];

export default entregaRoute;
