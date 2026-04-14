import { Injectable, inject, signal, computed } from '@angular/core';
import { AccountService } from 'app/core/auth/account.service';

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
export class NotificacionService {
  readonly notificaciones = signal<Notificacion[]>([]);

  readonly notificacionesGenerales = computed(() => this.notificaciones().filter(n => n.tipo !== 'MENSAJE'));

  readonly unreadCount = computed(() => this.notificacionesGenerales().length);

  private readonly accountService = inject(AccountService);
  private readonly chatService = inject(ChatService);
  private readonly tareaService = inject(TareaService);
  private readonly materialService = inject(MaterialService);
  private readonly entregaService = inject(EntregaService);
  private readonly mensajeService = inject(MensajeService);

  constructor() {
    this.cargarNotificaciones();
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
    const esProfe = roles.includes('ROLE_PROFESOR') || roles.includes('ROLE_ADMIN');

    const leidosLocal: string[] = JSON.parse(localStorage.getItem(`leidos_${loginActual}`) || '[]');
    this.notificaciones.set([]);

    // ==========================================
    // 1. CHATS Y NUEVOS MENSAJES (LA LÓGICA DEFINITIVA)
    // ==========================================
    this.chatService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(resChats => {
      const misChats = resChats.body ?? [];
      const mapaChats = new Map<number, any>();
      misChats.forEach(c => {
        if (c.id) mapaChats.set(c.id, c);
      });

      // 🔥 EL TRUCO: Pedimos los últimos mensajes directamente al servidor
      this.mensajeService.query({ size: 100, sort: ['id,desc'] }).subscribe(resMsgs => {
        const ultimosMensajes = resMsgs.body ?? [];
        const nuevasNotis: Notificacion[] = [];

        // Usamos un Set para no saturar al usuario con 5 notificaciones si hay 5 mensajes seguidos
        const chatsYaNotificados = new Set<number>();

        ultimosMensajes.forEach((msg: any) => {
          if (!msg.id || !msg.chat?.id) return;
          const chatId = msg.chat.id;

          // 1. Si el mensaje no es de mis salas, lo ignoro
          if (!mapaChats.has(chatId)) return;
          const chat = mapaChats.get(chatId);

          // 2. Si el mensaje lo escribí yo, lo ignoro
          const autorMsg = msg.autor?.login || msg.user?.login;
          if (autorMsg === loginActual) return;

          // 3. Si ya he notificado este chat en esta pasada, paso al siguiente
          if (chatsYaNotificados.has(chatId)) return;

          // 4. Creamos un ID único e imbatible basado en el ID del MENSAJE
          const notiId = `msg-${chatId}-${msg.id}`;
          if (leidosLocal.includes(notiId)) return;

          const isAviso = chat.nombre?.startsWith('[AVISO]');
          const isPrivado = chat.usuarioses && chat.usuarioses.length > 0;
          const isForo = !isAviso && !isPrivado;

          chatsYaNotificados.add(chatId);

          if (isAviso && !esProfe) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'AVISO',
              titulo: chat.nombre!.replace('[AVISO] ', ''),
              subtitulo: `Nuevo aviso de ${autorMsg}`,
              enlace: chat.curso?.id ? ['/cursos', chat.curso.id, 'view'] : ['/'],
              fecha: 'Reciente',
              leida: false,
              chatId: chatId,
            });
          } else if (isPrivado) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: `Mensaje de ${autorMsg}`,
              subtitulo: msg.texto || msg.contenido || 'Te ha enviado un mensaje',
              enlace: ['/chat', chatId, 'view'],
              fecha: 'Reciente',
              leida: false,
              chatId: chatId,
            });
          } else if (isForo) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'FORO',
              titulo: `Foro: ${chat.nombre}`,
              subtitulo: `${autorMsg} ha respondido al debate`,
              enlace: ['/chat', chatId, 'view'],
              fecha: 'Reciente',
              leida: false,
              chatId: chatId,
            });
          }
        });

        // 5. POR SI ACASO: Si alguien acaba de crear un chat vacío (sin mensajes aún)
        misChats.forEach(chat => {
          if (!chat.id || chatsYaNotificados.has(chat.id) || chat.admin?.login === loginActual) return;

          const notiId = `chat-new-${chat.id}`;
          if (leidosLocal.includes(notiId)) return;

          const isAviso = chat.nombre?.startsWith('[AVISO]');
          const isPrivado = chat.usuarioses && chat.usuarioses.length > 0;

          if (isPrivado) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'MENSAJE',
              titulo: `Nuevo chat privado`,
              subtitulo: `Sala creada por ${chat.admin?.login}`,
              enlace: ['/chat', chat.id, 'view'],
              fecha: 'Reciente',
              leida: false,
              chatId: chat.id,
            });
          } else if (isAviso && !esProfe) {
            nuevasNotis.push({
              id: notiId,
              tipo: 'AVISO',
              titulo: chat.nombre!.replace('[AVISO] ', ''),
              subtitulo: `Anuncio oficial de ${chat.admin?.login}`,
              enlace: chat.curso?.id ? ['/cursos', chat.curso.id, 'view'] : ['/'],
              fecha: 'Reciente',
              leida: false,
              chatId: chat.id,
            });
          }
        });

        this.añadirNotificacionesSeguras(nuevasNotis);
      });
    });

    // ==========================================
    // 2. TAREAS, MATERIALES Y NOTAS (ALUMNOS)
    // ==========================================
    if (!esProfe) {
      // Tareas
      this.tareaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const tareas = res.body ?? [];
        const nuevasTareas: Notificacion[] = [];
        tareas.forEach((t: any) => {
          if (!t.id) return;
          const notiId = `tarea-${t.id}`;
          if (!leidosLocal.includes(notiId)) {
            nuevasTareas.push({
              id: notiId,
              tipo: 'TAREA',
              titulo: `Nueva Tarea: ${t.titulo || 'Sin título'}`,
              subtitulo: t.tema?.curso?.nombre ? `Curso: ${t.tema.curso.nombre}` : 'Revisa el temario',
              enlace: t.tema?.id ? ['/tema', t.tema.id, 'view'] : ['/'],
              fecha: t.fechaLimite ? t.fechaLimite.toString() : 'Reciente',
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevasTareas);
      });

      // Materiales
      this.materialService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const materiales = res.body ?? [];
        const nuevosMat: Notificacion[] = [];
        materiales.forEach((m: any) => {
          if (!m.id) return;
          const notiId = `material-${m.id}`;
          if (!leidosLocal.includes(notiId)) {
            nuevosMat.push({
              id: notiId,
              tipo: 'MATERIAL',
              titulo: `Nuevo Material: ${m.titulo || m.nombre || 'Documento'}`,
              subtitulo: m.tema?.orden ? `Añadido al Tema ${m.tema.orden}` : 'Nuevo archivo',
              enlace: m.tema?.id ? ['/tema', m.tema.id, 'view'] : ['/'],
              fecha: 'Reciente',
              leida: false,
            });
          }
        });
        this.añadirNotificacionesSeguras(nuevosMat);
      });

      // Calificaciones (Notas)
      this.entregaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const misEntregas = res.body ?? [];
        const nuevasNotas: Notificacion[] = [];
        misEntregas.forEach((e: any) => {
          if (e.alumno?.login === loginActual && e.calificacion != null) {
            const notiId = `nota-${e.id}-${e.calificacion}`;
            if (!leidosLocal.includes(notiId)) {
              nuevasNotas.push({
                id: notiId,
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
        this.añadirNotificacionesSeguras(nuevasNotas);
      });
    }

    // ==========================================
    // 3. ENTREGAS DE ALUMNOS (PROFESORES)
    // ==========================================
    if (esProfe) {
      this.entregaService.query({ eagerload: true, size: 50, sort: ['id,desc'] }).subscribe(res => {
        const entregas = res.body ?? [];
        const nuevasEntregas: Notificacion[] = [];
        entregas.forEach((e: any) => {
          if (!e.id) return;
          const profeLogin = e.tarea?.tema?.curso?.profesor?.login;
          const esAdmin = roles.includes('ROLE_ADMIN');

          if (profeLogin === loginActual || esAdmin) {
            const notiId = `entrega-${e.id}`;
            if (!leidosLocal.includes(notiId)) {
              nuevasEntregas.push({
                id: notiId,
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
        this.añadirNotificacionesSeguras(nuevasEntregas);
      });
    }
  }

  // ==========================================
  // FUNCIONES DE UTILIDAD (NO TOCAR)
  // ==========================================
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
    const notisDelChat = this.notificaciones().filter(n => n.chatId === chatId);
    notisDelChat.forEach(noti => this.marcarComoLeida(noti.id));
  }
}
