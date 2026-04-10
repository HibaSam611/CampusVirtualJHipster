import { Component, inject, input, signal, OnDestroy, effect } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { IChat } from '../chat.model';
import { IMensaje } from 'app/entities/mensaje/mensaje.model';
import { MensajeService } from 'app/entities/mensaje/service/mensaje.service';
import { ChatService } from '../service/chat.service';
import { AccountService } from 'app/core/auth/account.service';
import { HttpResponse } from '@angular/common/http';
import dayjs from 'dayjs/esm';
import { AlertService } from 'app/core/util/alert.service';
import { faCheck, faCheckDouble, faPaperPlane, faChevronLeft } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'jhi-chat-detail',
  templateUrl: './chat-detail.html',
  standalone: true,
  imports: [RouterLink, FontAwesomeModule, FormatMediumDatetimePipe, FormsModule, CommonModule],
})
export class ChatDetail implements OnDestroy {
  readonly chat = input<IChat | null>(null);
  mensajes = signal<IMensaje[]>([]);
  nuevoMensajeTexto = signal<string>('');

  // Iconos
  faCheck = faCheck;
  faCheckDouble = faCheckDouble;
  faPaperPlane = faPaperPlane;
  faChevronLeft = faChevronLeft;

  protected mensajeService = inject(MensajeService);
  protected chatService = inject(ChatService);
  protected accountService = inject(AccountService);
  protected alertService = inject(AlertService);

  constructor() {
    effect(() => {
      const chatActual = this.chat();
      if (chatActual?.id) {
        this.loadMensajes(chatActual.id);
        this.setupWebsocket(chatActual.id);
        // MARCAMOS COMO LEÍDOS AL ENTRAR AL CHAT
        this.marcarMisMensajesComoLeidos(chatActual.id);
      }
    });
  }

  ngOnDestroy(): void {
    const chatActual = this.chat();
    if (chatActual?.id) {
      this.chatService.unsubscribeFromChat(chatActual.id);
    }
  }

  loadMensajes(chatId: number): void {
    this.mensajeService.query({ 'chatId.equals': chatId, sort: ['fechaEnvio,asc'] }).subscribe({
      next: (res: HttpResponse<IMensaje[]>) => {
        this.mensajes.set(res.body ?? []);
      },
    });
  }

  /**
   * Llama al backend para marcar los mensajes recibidos como leídos
   */
  marcarMisMensajesComoLeidos(chatId: number): void {
    this.mensajeService.marcarComoLeidos(chatId).subscribe({
      next: () => {
        // Actualizamos el estado visual localmente para no esperar a recargar
        this.mensajes.update(list =>
          list.map(m => (m.creador?.login !== this.accountService.account()?.login ? { ...m, leido: true } : m)),
        );
      },
      error: err => console.error('Error al marcar como leídos:', err),
    });
  }

  setupWebsocket(chatId: number): void {
    this.chatService.subscribeToChat(chatId);
    this.chatService.onNewMessage().subscribe((msg: IMensaje) => {
      // Si recibo un mensaje de otra persona estando dentro del chat, lo marco como leído
      if (msg.creador?.login !== this.accountService.account()?.login) {
        this.marcarMisMensajesComoLeidos(chatId);
      }

      this.mensajes.update(list => {
        const index = list.findIndex(m => !m.id && m.contenido === msg.contenido && m.creador?.login === msg.creador?.login);
        if (index !== -1) {
          const newList = [...list];
          newList[index] = msg;
          return newList;
        }
        if (!list.some(m => m.id === msg.id)) {
          return [...list, msg];
        }
        return list;
      });
    });
  }

  enviarMensaje(): void {
    const contenido = this.nuevoMensajeTexto().trim();
    const chatRef = this.chat();
    const account = this.accountService.account();
    const userId = (account as any)?.id;

    if (contenido && chatRef?.id && account && userId) {
      const nuevoMensaje: any = {
        id: null,
        contenido,
        fechaEnvio: dayjs(),
        leido: false, // Por defecto sale con un solo tick (gris)
        chat: { id: chatRef.id },
        creador: { id: userId, login: account.login },
      };

      this.nuevoMensajeTexto.set('');

      this.mensajeService.create(nuevoMensaje).subscribe({
        next: (mensajeGuardado: IMensaje) => {
          this.alertService.clear();
          this.mensajes.update(list => [...list, mensajeGuardado]);
          this.chatService.sendMessage(chatRef.id, mensajeGuardado);
        },
        error(err) {
          console.error('Error al enviar:', err);
        },
      });
    }
  }
  obtenerNombreChat(): string {
    const chatActual = this.chat();
    if (!chatActual) return 'Cargando...';

    // Si tiene curso, mostramos el nombre del chat/curso
    if (chatActual.curso) {
      return chatActual.nombre ?? chatActual.curso.nombre ?? 'Foro';
    }

    const myLogin = this.accountService.account()?.login;

    // Caso 1: Yo creé el chat (soy el admin)
    if (chatActual.admin?.login === myLogin) {
      // Buscamos en la lista de usuarios al que NO soy yo
      const interlocutor = chatActual.usuarioses?.find(u => u.login !== myLogin);
      return interlocutor?.login ?? 'Usuario';
    }

    // Caso 2: Alguien me invitó (yo no soy el admin)
    // El nombre que quiero ver es el de la persona que me invitó
    return chatActual.admin?.login ?? 'Usuario';
  }

  previousState(): void {
    globalThis.history.back();
  }
}
