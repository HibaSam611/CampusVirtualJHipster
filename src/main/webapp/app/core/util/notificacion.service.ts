/* eslint-disable @typescript-eslint/no-unnecessary-condition */
/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable @typescript-eslint/no-unsafe-return */
/* eslint-disable @typescript-eslint/explicit-function-return-type */
import { Injectable, inject, signal, computed, effect, OnDestroy } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { AccountService } from 'app/core/auth/account.service';
import { TrackerService } from 'app/core/tracker/tracker.service';
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';
import { TranslateService } from '@ngx-translate/core';

import { ChatService } from 'app/entities/chat/service/chat.service';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { MaterialService } from 'app/entities/material/service/material.service';
import { EntregaService } from 'app/entities/entrega/service/entrega.service';
import { MensajeService } from 'app/entities/mensaje/service/mensaje.service';
import { TemaService } from 'app/entities/tema/service/tema.service'; // 🔥 AÑADIDO: Para notificar temas
import { CursoService } from 'app/entities/curso/service/curso.service'; // 🔥 AÑADIDO: Para notificar matrículas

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
  private readonly temaService = inject(TemaService); // 🔥 AÑADIDO
  private readonly cursoService = inject(CursoService); // 🔥 AÑADIDO
  private readonly translateService = inject(TranslateService);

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
        setTimeout(() => {
          this.cargarNotificaciones();
        }, 500);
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
              subtitulo: this.translateService.instant('notificaciones.subtitulo.aviso', { autor: autorMsg }),
              enlace: chat.curso?.id ? ['/cursos', chat.curso.id, 'view'] : ['/'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          } else if (isPrivado) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: this.translateService.instant('notificaciones.titulo.mensajePrivado', { autor: autorMsg }),
              subtitulo: msg.contenido || this.translateService.instant('notificaciones.subtitulo.nuevoMensaje'),
              enlace: ['/chat', chatId, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
              chatId,
            });
          } else if (!isAdmin) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'FORO',
              titulo: this.translateService.instant('notificaciones.titulo.foro', { nombreChat: chat.nombre }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.aviso', { autor: autorMsg }),
              enlace: ['/chat', chatId, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });

        misChats.forEach(chat => {
          if (chatsConMensaje.has(chat.id) || chat.admin?.login === loginActual) return;
          const notiId = `chat-new-${chat.id}`;

          // 🔥 SOLUCIÓN: Si ya he entrado a ver el chat nuevo, lo marco como leído automáticamente
          if (this.router.url.includes(`/chat/${chat.id}/view`)) {
            if (!leidosLocal.includes(notiId)) {
              leidosLocal.push(notiId);
              localStorage.setItem(`leidos_${loginActual}`, JSON.stringify(leidosLocal));
            }
            return;
          }

          if (leidosLocal.includes(notiId)) return;

          if (chat.usuarioses && chat.usuarioses.length > 0 && mapaChats.has(chat.id)) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: this.translateService.instant('notificaciones.titulo.nuevoChatPrivado'),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.iniciadoPor', { autor: chat.admin?.login }),
              enlace: ['/chat', chat.id, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
              chatId: chat.id,
            });
          } else if (!isAdmin && !isProfesor) {
            // Foro nuevo vacío creado por un profe
            nuevasNotis.push({
              id: notiId,
              tipo: 'FORO',
              titulo: this.translateService.instant('notificaciones.titulo.nuevoForo', { nombre: chat.nombre }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.foroCreado'),
              enlace: ['/chat', chat.id, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });

        this.añadirNotificacionesSeguras(nuevasNotis);
      });
    });

    if (isAlumno) {
      // 🔥 AÑADIDO: Detección de matrículas (Cursos nuevos)
      this.cursoService.getMiMochila({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((c: any) => {
          if (!c.id) return;
          const id = `matricula-${c.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'AVISO',
              titulo: this.translateService.instant('notificaciones.titulo.nuevoCurso', { curso: c.nombre || 'Nuevo Curso' }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.matriculado'),
              enlace: ['/cursos', c.id, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      // 🔥 AÑADIDO: Detección de nuevos temas
      this.temaService.query({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((t: any) => {
          if (!t.id) return;
          const id = `tema-${t.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'MATERIAL',
              titulo: this.translateService.instant('notificaciones.titulo.nuevoTema', { tema: t.titulo || 'Nuevo Tema' }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.temaDisponible'),
              enlace: ['/tema', t.id, 'view'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      this.tareaService.query({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((t: any) => {
          if (!t.id) return;
          const id = `tarea-${t.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'TAREA',
              titulo: this.translateService.instant('notificaciones.titulo.nuevaTarea', { titulo: t.titulo || 'Sin título' }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.revisaTemario'),
              enlace: t.tema?.id ? ['/tema', t.tema.id, 'view'] : ['/'],
              fecha: t.fechaLimite ? t.fechaLimite.toString() : this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      this.materialService.query({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((m: any) => {
          if (!m.id) return;
          const id = `material-${m.id}`;
          if (!leidosLocal.includes(id)) {
            nuevas.push({
              id,
              tipo: 'MATERIAL',
              titulo: this.translateService.instant('notificaciones.titulo.nuevoMaterial', { nombre: m.titulo || m.nombre || 'Documento' }),
              subtitulo: this.translateService.instant('notificaciones.subtitulo.nuevoArchivo'),
              enlace: m.tema?.id ? ['/tema', m.tema.id, 'view'] : ['/'],
              fecha: this.translateService.instant('notificaciones.fecha.reciente'),
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });

      this.entregaService.query({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((e: any) => {
          if (e.alumno?.login === loginActual && e.nota != null) {
            const id = `nota-${e.id}-${e.nota}`;
            if (!leidosLocal.includes(id)) {
              nuevas.push({
                id,
                tipo: 'TAREA',
                titulo: this.translateService.instant('notificaciones.titulo.tareaCalificada'),
                subtitulo: this.translateService.instant('notificaciones.subtitulo.notaRecibida', { nota: e.nota }),
                enlace: ['/calificaciones'],
                fecha: this.translateService.instant('notificaciones.fecha.reciente'),
                leida: false,
              });
            }
          }
        });
        this.añadirNotificacionesSeguras(nuevas);
      });
    }

    if (isProfesor) {
      this.entregaService.query({ size: 50, sort: ['id,desc'] }).subscribe(res => {
        const nuevas: Notificacion[] = [];
        (res.body ?? []).forEach((e: any) => {
          if (!e.id) return;
          if (e.alumno?.login !== loginActual && e.nota == null) {
            const id = `entrega-${e.id}`;
            if (!leidosLocal.includes(id)) {
              nuevas.push({
                id,
                tipo: 'ENTREGA',
                titulo: this.translateService.instant('notificaciones.titulo.entregaRecibida'),
                subtitulo: this.translateService.instant('notificaciones.subtitulo.alumnoEntrego', {
                  alumno: e.alumno?.login || 'Un alumno',
                }),
                enlace: e.tarea?.id ? ['/tarea', e.tarea.id, 'view'] : ['/'],
                fecha: this.translateService.instant('notificaciones.fecha.reciente'),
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

  // 👇 El método de tu compañera, sano y salvo al final del archivo
  marcarTodasGeneralesComoLeidas(): void {
    const generales = this.notificacionesGenerales();
    generales.forEach(noti => this.marcarComoLeida(noti.id));
  }
}
