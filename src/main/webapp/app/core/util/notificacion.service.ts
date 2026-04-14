import { Injectable, inject, signal, computed, effect, OnDestroy } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { TrackerService } from 'app/core/tracker/tracker.service';
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';

import { ChatService } from 'app/entities/chat/service/chat.service';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { MaterialService } from 'app/entities/material/service/material.service';
import { EntregaService } from 'app/entities/entrega/service/entrega.service';
import { MensajeService } from 'app/entities/mensaje/service/mensaje.service';

export interface Notificacion {
  id: string;
  tipo: 'AVISO' | 'MENSAJE' | 'FORO' | 'TAREA' | 'MATERIAL' | 'ENTREGA';
  titulo: string;
  subtitulo: string;
  enlace: any[];
  fecha: string;
  leida: boolean;
  chatId?: number;
}

@Injectable({ providedIn: 'root' })
export class NotificacionService implements OnDestroy {
  readonly notificaciones = signal<Notificacion[]>([]);

  readonly notificacionesGenerales = computed(() => this.notificaciones().filter(n => n.tipo !== 'MENSAJE'));

  readonly unreadCount = computed(() => this.notificacionesGenerales().length);

  private readonly accountService = inject(AccountService);
  private readonly router = inject(Router);
  private readonly trackerService = inject(TrackerService);
  private readonly chatService = inject(ChatService);
  private readonly mensajeService = inject(MensajeService);
  private readonly tareaService = inject(TareaService);
  private readonly materialService = inject(MaterialService);
  private readonly entregaService = inject(EntregaService);

  private wsSubscription?: Subscription;
  private routerSubscription?: Subscription;

  constructor() {
    effect(
      () => {
        const account = this.accountService.account();
        if (account) {
          this.cargarNotificaciones();
          this.conectarWebsocketGlobal(account.login);
        } else {
          this.desconectarWebsocket();
          this.notificaciones.set([]);
        }
      },
      { allowSignalWrites: true },
    );

    this.routerSubscription = this.router.events.pipe(filter(event => event instanceof NavigationEnd)).subscribe(() => {
      this.cargarNotificaciones();
    });
  }

  ngOnDestroy(): void {
    this.desconectarWebsocket();
    this.routerSubscription?.unsubscribe();
  }

  private conectarWebsocketGlobal(login: string): void {
    this.desconectarWebsocket();
    const stomp = this.trackerService.stompClient;
    if (stomp) {
      this.wsSubscription = stomp.watch(`/topic/notifications/${login}`).subscribe(() => {
        this.cargarNotificaciones();
      });
    }
  }

  private desconectarWebsocket(): void {
    if (this.wsSubscription) {
      this.wsSubscription.unsubscribe();
      this.wsSubscription = undefined;
    }
  }

  private añadirNotificacionesSeguras(nuevas: Notificacion[]) {
    this.notificaciones.update(actuales => {
      const mapa = new Map();
      actuales.forEach(n => mapa.set(n.id, n));
      nuevas.forEach(n => mapa.set(n.id, n));
      return Array.from(mapa.values());
    });
  }

  cargarNotificaciones(): void {
    const account = this.accountService.account();
    if (!account) return;

    const loginActual = account.login;
    const roles = account.authorities || [];

    const isAdmin = roles.includes('ROLE_ADMIN');
    const isProfesor = roles.includes('ROLE_PROFESOR');
    const isAlumno = !isAdmin && !isProfesor;

    const leidosLocal: string[] = JSON.parse(localStorage.getItem(`leidos_${loginActual}`) || '[]');

    this.chatService.query({ size: 100 }).subscribe(resChats => {
      const misChats = resChats.body ?? [];
      const mapaChats = new Map<number, any>();

      misChats.forEach(c => {
        if (!c.id) return;
        const isPrivado = c.usuarioses && c.usuarioses.length > 0;

        if (isAdmin && !isPrivado) return;

        if (isPrivado) {
          const soyParticipante = c.admin?.login === loginActual || c.usuarioses?.some((u: any) => u.login === loginActual);
          if (!soyParticipante) return;
        }
        mapaChats.set(c.id, c);
      });

      this.mensajeService.query({ size: 100, sort: ['id,desc'] }).subscribe(resMsgs => {
        const ultimosMensajes = resMsgs.body ?? [];
        const nuevasNotis: Notificacion[] = [];
        const chatsConMensaje = new Set<number>();

        ultimosMensajes.forEach((msg: any) => {
          if (!msg.id || !msg.chat?.id) return;
          const chatId = msg.chat.id;

          if (!mapaChats.has(chatId)) return;
          if (msg.contenido === '[PING_LEIDO]') return;

          const autorMsg = msg.creador?.login || msg.autor?.login || msg.user?.login;
          if (autorMsg === loginActual) return;

          const chat = mapaChats.get(chatId);
          const isAviso = chat.nombre?.startsWith('[AVISO]');
          const isPrivado = chat.usuarioses && chat.usuarioses.length > 0;
          const notiId = `msg-${msg.id}`;

          if (this.router.url.includes(`/chat/${chatId}/view`)) {
            if (!leidosLocal.includes(notiId)) {
              leidosLocal.push(notiId);
              localStorage.setItem(`leidos_${loginActual}`, JSON.stringify(leidosLocal));
            }
            return;
          }

          if (leidosLocal.includes(notiId)) return;

          chatsConMensaje.add(chatId);

          if (isAviso && isAlumno) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'AVISO',
              titulo: chat.nombre!.replace('[AVISO] ', ''),
              subtitulo: `Anuncio de ${autorMsg}`,
              enlace: chat.curso?.id ? ['/cursos', chat.curso.id, 'view'] : ['/'],
              fecha: 'Reciente',
              leida: false,
            });
          } else if (isPrivado) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: `Mensaje de ${autorMsg}`,
              subtitulo: msg.contenido || 'Nuevo mensaje',
              enlace: ['/chat', chatId, 'view'],
              fecha: 'Reciente',
              leida: false,
              chatId: chatId,
            });
          } else if (!isAdmin) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'FORO',
              titulo: `Foro: ${chat.nombre}`,
              subtitulo: `Mensaje de ${autorMsg}`,
              enlace: ['/chat', chatId, 'view'],
              fecha: 'Reciente',
              leida: false,
            });
          }
        });

        misChats.forEach(chat => {
          if (chatsConMensaje.has(chat.id) || chat.admin?.login === loginActual) return;
          const notiId = `chat-new-${chat.id}`;
          if (leidosLocal.includes(notiId)) return;

          if (chat.usuarioses && chat.usuarioses.length > 0 && mapaChats.has(chat.id)) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: `Nuevo chat privado`,
              subtitulo: `Iniciado por ${chat.admin?.login}`,
              enlace: ['/chat', chat.id, 'view'],
              fecha: 'Reciente',
              leida: false,
              chatId: chat.id,
            });
          }
        });

        this.añadirNotificacionesSeguras(nuevasNotis);
      });
    });

    if (isAlumno) {
      this.tareaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((t: any) => {
          if (!t.id) return;
          const id = `tarea-${t.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'TAREA',
              titulo: `Nueva Tarea: ${t.titulo || 'Sin título'}`,
              subtitulo: t.tema?.curso?.nombre ? `Curso: ${t.tema.curso.nombre}` : 'Revisa el temario',
              enlace: t.tema?.id ? ['/tema', t.tema.id, 'view'] : ['/'],
              fecha: t.fechaLimite ? t.fechaLimite.toString() : 'Reciente',
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      this.materialService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((m: any) => {
          if (!m.id) return;
          const id = `material-${m.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'MATERIAL',
              titulo: `Nuevo Material: ${m.titulo || m.nombre || 'Documento'}`,
              subtitulo: m.tema?.orden ? `Añadido al Tema ${m.tema.orden}` : 'Nuevo archivo',
              enlace: m.tema?.id ? ['/tema', m.tema.id, 'view'] : ['/'],
              fecha: 'Reciente',
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      this.entregaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((e: any) => {
          if (e.alumno?.login === loginActual && e.calificacion != null) {
            const id = `nota-${e.id}-${e.calificacion}`;
            if (!leidosLocal.includes(id)) {
              nuevas.push({
                id,
                tipo: 'TAREA',
                titulo: `¡Tarea Calificada!`,
                subtitulo: `Has sacado un ${e.calificacion} en ${e.tarea?.titulo}`,
                enlace: ['/calificaciones'],
                fecha: 'Reciente',
                leida: false,
              });
            }
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });
    }

    if (isProfesor) {
      this.entregaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((e: any) => {
          if (!e.id) return;
          if (e.tarea?.tema?.curso?.profesor?.login === loginActual) {
            const id = `entrega-${e.id}`;
            if (!leidosLocal.includes(id)) {
              nuevas.push({
                id,
                tipo: 'ENTREGA',
                titulo: `Nueva entrega recibida`,
                subtitulo: `${e.alumno?.login || 'Un alumno'} ha entregado la tarea`,
                enlace: e.tarea?.id ? ['/tarea', e.tarea.id, 'view'] : ['/'],
                fecha: e.fechaEntrega ? e.fechaEntrega.toString() : 'Reciente',
                leida: false,
              });
            }
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });
    }
  }

  countPorTipo(tipo: 'AVISO' | 'MENSAJE' | 'FORO' | 'TAREA' | 'MATERIAL' | 'ENTREGA'): number {
    return this.notificaciones().filter(n => n.tipo === tipo).length;
  }

  tieneNotificacion(chatId: number): boolean {
    return this.notificaciones().some(n => n.chatId === chatId && n.tipo === 'MENSAJE');
  }

  marcarComoLeida(notiId: string): void {
    const account = this.accountService.account();
    if (!account) return;

    const loginActual = account.login;
    const leidosLocal: string[] = JSON.parse(localStorage.getItem(`leidos_${loginActual}`) || '[]');

    if (!leidosLocal.includes(notiId)) {
      leidosLocal.push(notiId);
      localStorage.setItem(`leidos_${loginActual}`, JSON.stringify(leidosLocal));
    }

    const filtradas = this.notificaciones().filter(n => n.id !== notiId);
    this.notificaciones.set(filtradas);
  }

  marcarChatComoLeido(chatId: number): void {
    const notisDelChat = this.notificaciones().filter(n => n.chatId === chatId && n.tipo === 'MENSAJE');
    notisDelChat.forEach(noti => this.marcarComoLeida(noti.id));
  }
}
