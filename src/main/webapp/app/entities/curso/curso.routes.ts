/* eslint-disable prettier/prettier */
import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import CursoResolve from './route/curso-routing-resolve.service';

const cursoRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/curso').then(m => m.Curso),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'otros-cursos',
    loadComponent: () => import('./otros-cursos/otros-cursos').then(m => m.OtrosCursos),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'mis-cursos',
    loadComponent: () => import('./mis-cursos/mis-cursos').then(m => m.MisCursos),
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/curso-detail').then(m => m.CursoDetail),
    resolve: {
      curso: CursoResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/curso-update').then(m => m.CursoUpdate),
    resolve: {
      curso: CursoResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/curso-update').then(m => m.CursoUpdate),
    resolve: {
      curso: CursoResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'], // <-- ¡AQUÍ ESTÁ EL CANDADO!
    },
    canActivate: [UserRouteAccessService],
  },
];

export default cursoRoute;
