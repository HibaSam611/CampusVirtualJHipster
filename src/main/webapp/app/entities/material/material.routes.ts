import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import MaterialResolve from './route/material-routing-resolve.service';

const materialRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/material').then(m => m.Material),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/material-detail').then(m => m.MaterialDetail),
    resolve: {
      material: MaterialResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/material-update').then(m => m.MaterialUpdate),
    resolve: {
      material: MaterialResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'], // <-- ¡AQUÍ ESTÁ EL CANDADO!
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/material-update').then(m => m.MaterialUpdate),
    resolve: {
      material: MaterialResolve,
    },
    data: {
      authorities: ['ROLE_ADMIN', 'ROLE_PROFESOR'], // <-- ¡AQUÍ ESTÁ EL CANDADO!
    },
    canActivate: [UserRouteAccessService],
  },
];

export default materialRoute;
