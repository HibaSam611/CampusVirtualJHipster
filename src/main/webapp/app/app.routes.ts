import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

import { errorRoute } from './layouts/error/error.route';

const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./home/home'),
    title: 'global.menu.home',
  },
  {
    path: 'calendario',
    loadComponent: () => import('./calendario/calendario').then(m => m.Calendario),
    title: 'campusVirtualMelitApp.calendario.title',
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'calificaciones',
    loadComponent: () => import('./entities/calificaciones/calificaciones'),
    title: 'global.calificaciones.title.cursos',
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'admin',
    data: {
      authorities: [Authority.ADMIN],
    },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/admin.routes'),
  },
  {
    path: 'account',
    loadChildren: () => import('./account/account.route'),
  },
  {
    path: 'login',
    loadComponent: () => import('./login/login'),
    title: 'login.title',
  },
  {
    path: '',
    loadChildren: () => import('./entities/entity.routes'),
  },
  ...errorRoute,
];

export default routes;
