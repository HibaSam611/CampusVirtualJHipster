import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TareaResolve from './route/tarea-routing-resolve.service';

const tareaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tarea').then(m => m.Tarea),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tarea-detail').then(m => m.TareaDetail),
    resolve: {
      tarea: TareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tarea-update').then(m => m.TareaUpdate),
    resolve: {
      tarea: TareaResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tarea-update').then(m => m.TareaUpdate),
    resolve: {
      tarea: TareaResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'],
    },
    canActivate: [UserRouteAccessService],
  },
];

export default tareaRoute;
