import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TemaResolve from './route/tema-routing-resolve.service';

const temaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tema').then(m => m.Tema),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tema-detail').then(m => m.TemaDetail),
    resolve: {
      tema: TemaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tema-update').then(m => m.TemaUpdate),
    resolve: {
      tema: TemaResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'], // <-- ¡AQUÍ ESTÁ EL CANDADO!
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tema-update').then(m => m.TemaUpdate),
    resolve: {
      tema: TemaResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'], // <-- ¡AQUÍ ESTÁ EL CANDADO!
    },
    canActivate: [UserRouteAccessService],
  },
];

export default temaRoute;
