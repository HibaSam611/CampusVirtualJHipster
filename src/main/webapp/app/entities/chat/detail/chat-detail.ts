import { Component, inject, input, signal, OnDestroy, effect, ViewChild, ElementRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { FormsModule } from '@angular/forms';
import { CommonModule, NgClass } from '@angular/common'; // Añadido NgClass por si acaso
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { IChat } from '../chat.model';
import { IMensaje } from 'app/entities/mensaje/mensaje.model';
import { MensajeService } from 'app/entities/mensaje/service/mensaje.service';
import { ChatService } from '../service/chat.service';
import { AccountService } from 'app/core/auth/account.service';
import { HttpResponse } from '@angular/common/http';
import dayjs from 'dayjs/esm';
import { AlertService } from 'app/core/util/alert.service';
import { faCheck, faCheckDouble, faPaperPlane, faChevronLeft, faTrash } from '@fortawesome/free-solid-svg-icons';
import { Subscription } from 'rxjs';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';

// 👇 LAS IMPORTACIONES QUE SACAMOS DEL UPDATE
import { TranslateModule } from '@ngx-translate/core';
import { TranslateDirective } from 'app/shared/language';

@Component({
  selector: 'jhi-chat-detail',
  templateUrl: './chat-detail.html',
  styleUrl: './chat-detail.scss',
  standalone: true,
  // 👇 AHORA LOS IMPORTS COINCIDEN CON EL UPDATE QUE SÍ FUNCIONA
  imports: [
    RouterLink,
    FontAwesomeModule,
    FormatMediumDatetimePipe,
    FormsModule,
    CommonModule,
    NgClass,
    TranslateModule, // Necesario para el pipe | translate
    TranslateDirective, // Necesario para jhiTranslate
  ],
})
export class ChatDetail implements OnDestroy {
  readonly chat = input<IChat | null>(null);
  mensajes = signal<IMensaje[]>([]);
  nuevoMensajeTexto = signal<string>('');

  @ViewChild('scrollMe') private myScrollContainer!: ElementRef;

  // Iconos
  faCheck = faCheck;
  faCheckDouble = faCheckDouble;
  faPaperPlane = faPaperPlane;
  faChevronLeft = faChevronLeft;
  faTrash = faTrash;

  protected mensajeService = inject(MensajeService);
  protected chatService = inject(ChatService);
  protected accountService = inject(AccountService);
  protected alertService = inject(AlertService);
  protected modalService = inject(NgbModal);

  private wsSubscription?: Subscription;

  constructor() {
    effect(() => {
      const chatActual = this.chat();
      if (chatActual?.id) {
        this.loadMensajes(chatActual.id);
        this.setupWebsocket(chatActual.id);
        this.marcarMisMensajesComoLeidos(chatActual.id);
      }
    });
  }

  ngOnDestroy(): void {
    const chatActual = this.chat();
    if (chatActual?.id) {
      this.chatService.unsubscribeFromChat(chatActual.id);
    }
    if (this.wsSubscription) {
      this.wsSubscription.unsubscribe();
    }
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      try {
        if (this.myScrollContainer) {
          this.myScrollContainer.nativeElement.scrollTop = this.myScrollContainer.nativeElement.scrollHeight;
        }
      } catch (err) {}
    }, 100);
  }

  loadMensajes(chatId: number): void {
    this.mensajeService.query({ 'chatId.equals': chatId, sort: ['fechaEnvio,asc'] }).subscribe({
      next: (res: HttpResponse<IMensaje[]>) => {
        this.mensajes.set(res.body ?? []);
        this.scrollToBottom();
      },
    });
  }

  marcarMisMensajesComoLeidos(chatId: number): void {
    this.mensajeService.marcarComoLeidos(chatId).subscribe({
      next: () => {
        this.mensajes.update(list =>
          list.map(m => (m.creador?.login !== this.accountService.account()?.login ? { ...m, leido: true } : m)),
        );

        const account = this.accountService.account();
        if (account) {
          const pingSilencioso: any = {
            id: -1,
            contenido: '[PING_LEIDO]',
            chat: { id: chatId },
            creador: { login: account.login },
          };
          this.chatService.sendMessage(chatId, pingSilencioso);
        }
      },
      error: err => console.error('Error al marcar como leídos:', err),
    });
  }

  setupWebsocket(chatId: number): void {
    this.chatService.subscribeToChat(chatId);

    if (this.wsSubscription) {
      this.wsSubscription.unsubscribe();
    }

    this.wsSubscription = this.chatService.onNewMessage().subscribe((data: any) => {
      let msg: IMensaje;
      if (Array.isArray(data)) {
        msg = data[data.length - 1];
      } else {
        msg = data;
      }

      if (!msg) return;

      if (msg.contenido === '[PING_LEIDO]') {
        if (msg.creador?.login !== this.accountService.account()?.login) {
          this.mensajes.update(list => list.map(m => ({ ...m, leido: true })));
        }
        return;
      }

      if (msg.fechaEnvio) {
        msg.fechaEnvio = dayjs(msg.fechaEnvio);
      }

      if (msg.creador?.login !== this.accountService.account()?.login) {
        this.marcarMisMensajesComoLeidos(chatId);
        this.mensajes.update(list => list.map(m => ({ ...m, leido: true })));
      }

      this.mensajes.update(list => {
        if (msg.id && list.some(m => m.id === msg.id)) {
          return list;
        }
        return [...list, msg];
      });

      this.scrollToBottom();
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
        leido: false,
        chat: { id: chatRef.id },
        creador: { id: userId, login: account.login },
        autor: { id: userId, login: account.login },
        user: { id: userId, login: account.login },
      };

      this.nuevoMensajeTexto.set('');

      this.mensajeService.create(nuevoMensaje).subscribe({
        next: (mensajeGuardado: IMensaje) => {
          this.mensajes.update(list => [...list, mensajeGuardado]);
          this.chatService.sendMessage(chatRef.id, mensajeGuardado);
          this.scrollToBottom();
        },
        error: err => console.error('Error enviando mensaje', err),
      });
    }
  }

  obtenerNombreChat(): string {
    const chatActual = this.chat();
    if (!chatActual) return 'Cargando...';
    if (chatActual.curso) return chatActual.nombre ?? chatActual.curso.nombre ?? 'Foro';
    const myLogin = this.accountService.account()?.login;
    if (chatActual.admin?.login === myLogin) {
      const interlocutor = chatActual.usuarioses?.find(u => u.login !== myLogin);
      return interlocutor?.login ?? 'Usuario';
    }
    return chatActual.admin?.login ?? 'Usuario';
  }

  previousState(): void {
    globalThis.history.back();
  }
}
