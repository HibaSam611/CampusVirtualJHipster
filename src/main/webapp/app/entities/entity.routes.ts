import { Routes } from '@angular/router';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'campusVirtualMelitApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'user-management',
    data: {
      pageTitle: 'userManagement.home.title',
      authorities: ['ROLE_ADMIN'],
    },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'cursos',
    data: { pageTitle: 'campusVirtualMelitApp.curso.home.title' },
    loadChildren: () => import('./curso/curso.routes'),
  },
  {
    path: 'tema',
    data: { pageTitle: 'campusVirtualMelitApp.tema.home.title' },
    loadChildren: () => import('./tema/tema.routes'),
  },
  {
    path: 'material',
    data: { pageTitle: 'campusVirtualMelitApp.material.home.title' },
    loadChildren: () => import('./material/material.routes'),
  },
  {
    path: 'tarea',
    data: { pageTitle: 'campusVirtualMelitApp.tarea.home.title' },
    loadChildren: () => import('./tarea/tarea.routes'),
  },
  {
    path: 'entrega',
    data: { pageTitle: 'campusVirtualMelitApp.entrega.home.title' },
    loadChildren: () => import('./entrega/entrega.routes'),
  },
  {
    path: 'chat',
    data: { pageTitle: 'campusVirtualMelitApp.chat.home.title' },
    loadChildren: () => import('./chat/chat.routes'),
  },
  {
    path: 'mensaje',
    data: { pageTitle: 'campusVirtualMelitApp.mensaje.home.title' },
    loadChildren: () => import('./mensaje/mensaje.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
