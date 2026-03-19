import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import MensajeResolve from './route/mensaje-routing-resolve.service';

const mensajeRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/mensaje').then(m => m.Mensaje),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/mensaje-detail').then(m => m.MensajeDetail),
    resolve: {
      mensaje: MensajeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/mensaje-update').then(m => m.MensajeUpdate),
    resolve: {
      mensaje: MensajeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/mensaje-update').then(m => m.MensajeUpdate),
    resolve: {
      mensaje: MensajeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default mensajeRoute;
