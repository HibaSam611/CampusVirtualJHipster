import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ChatResolve from './route/chat-routing-resolve.service';

const chatRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/chat').then(m => m.Chat),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/chat-detail').then(m => m.ChatDetail),
    resolve: {
      chat: ChatResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/chat-update').then(m => m.ChatUpdate),
    resolve: {
      chat: ChatResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/chat-update').then(m => m.ChatUpdate),
    resolve: {
      chat: ChatResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default chatRoute;
