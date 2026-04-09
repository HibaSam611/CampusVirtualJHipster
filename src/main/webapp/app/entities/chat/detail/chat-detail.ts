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
    // Ordenamos por fecha para asegurar que al recargar aparezcan en orden
    this.mensajeService.query({ 'chatId.equals': chatId, sort: ['fechaEnvio,asc'] }).subscribe({
      next: (res: HttpResponse<IMensaje[]>) => {
        this.mensajes.set(res.body ?? []);
      },
    });
  }

  setupWebsocket(chatId: number): void {
    this.chatService.subscribeToChat(chatId);
    this.chatService.onNewMessage().subscribe((msg: IMensaje) => {
      this.mensajes.update(list => {
        // Si el mensaje es mío y ya lo tengo en la lista (sin ID), le actualizamos el ID
        const index = list.findIndex(m => !m.id && m.contenido === msg.contenido && m.creador?.login === msg.creador?.login);
        if (index !== -1) {
          const newList = [...list];
          newList[index] = msg;
          return newList;
        }
        // Si es de otro y no está, lo añadimos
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

    // Importante: Necesitamos el ID del usuario. JHipster suele guardarlo en account.id o podemos tiparlo.
    // Si 'account' no tiene ID en el TS, lo forzamos como 'any' para extraerlo si existe en el objeto real.
    const userId = (account as any)?.id;

    if (contenido && chatRef?.id && account && userId) {
      const nuevoMensaje: any = {
        id: null,
        contenido,
        fechaEnvio: dayjs(),
        leido: false, // <--- Soluciona el error de 'leido must not be null'
        chat: { id: chatRef.id },
        creador: { id: userId, login: account.login }, // <--- Soluciona el error de 'creador must not be null'
      };

      // 1. Limpiamos el input
      this.nuevoMensajeTexto.set('');

      // 2. Llamada al servicio (devuelve IMensaje directamente, no HttpResponse)
      this.mensajeService.create(nuevoMensaje).subscribe({
        next: (mensajeGuardado: IMensaje) => {
          this.alertService.clear();
          // 3. Actualizamos la lista local
          this.mensajes.update(list => [...list, mensajeGuardado]);

          // 4. Notificamos por WebSocket
          this.chatService.sendMessage(chatRef.id, mensajeGuardado);
        },
        error(err) {
          console.error('Error al enviar:', err);
          // Si el error dice que 'userId' es null, es que el account no trae el ID
          if (!userId) {
            alert('Error: No se pudo identificar tu ID de usuario.');
          }
        },
      });
    } else if (!userId) {
      console.error('El objeto account no contiene el ID del usuario.');
      alert('Error de sesión: No se encuentra el ID del usuario.');
    }
  }

  previousState(): void {
    globalThis.history.back();
  }
}
