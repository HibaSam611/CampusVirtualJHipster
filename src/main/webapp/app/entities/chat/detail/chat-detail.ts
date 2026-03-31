import { Component, inject, input, signal, OnInit, effect } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { IChat } from '../chat.model';
import { IMensaje } from 'app/entities/mensaje/mensaje.model';
import { MensajeService } from 'app/entities/mensaje/service/mensaje.service';
import { HttpResponse } from '@angular/common/http';

@Component({
  selector: 'jhi-chat-detail',
  templateUrl: './chat-detail.html',
  standalone: true,
  imports: [RouterLink, FontAwesomeModule, FormatMediumDatetimePipe],
})
export class ChatDetail {
  readonly chat = input<IChat | null>(null);
  mensajes = signal<IMensaje[]>([]); // Aquí guardamos las respuestas

  protected mensajeService = inject(MensajeService);

  constructor() {
    effect(() => {
      const chatActual = this.chat();
      if (chatActual?.id) {
        this.loadMensajes(chatActual.id);
      }
    });
  }

  loadMensajes(chatId: number): void {
    this.mensajeService.query({ 'chatId.equals': chatId, sort: ['fechaEnvio,asc'] }).subscribe({
      next: (res: HttpResponse<IMensaje[]>) => {
        this.mensajes.set(res.body ?? []);
      },
    });
  }

  previousState(): void {
    globalThis.history.back();
  }
}
