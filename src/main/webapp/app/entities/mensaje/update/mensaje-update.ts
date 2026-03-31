import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map, take } from 'rxjs/operators';

import { IChat } from 'app/entities/chat/chat.model';
import { ChatService } from 'app/entities/chat/service/chat.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IMensaje } from '../mensaje.model';
import { MensajeService } from '../service/mensaje.service';
import { AccountService } from 'app/core/auth/account.service'; // <-- Necesario para el autor

import { MensajeFormGroup, MensajeFormService } from './mensaje-form.service';
import dayjs from 'dayjs/esm';

@Component({
  selector: 'jhi-mensaje-update',
  templateUrl: './mensaje-update.html',
  standalone: true,
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class MensajeUpdate implements OnInit {
  readonly isSaving = signal(false);
  mensaje: IMensaje | null = null;

  chatsSharedCollection = signal<IChat[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  editForm!: MensajeFormGroup;

  protected mensajeService = inject(MensajeService);
  protected mensajeFormService = inject(MensajeFormService);
  protected chatService = inject(ChatService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  protected accountService = inject(AccountService); // <-- Inyectamos cuenta

  compareChat = (o1: IChat | null, o2: IChat | null): boolean => this.chatService.compareChat(o1, o2);
  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.editForm = this.mensajeFormService.createMensajeFormGroup();
    this.activatedRoute.data.subscribe(({ mensaje }) => {
      this.mensaje = mensaje;

      // Lógica para nuevas respuestas en el foro
      if (!mensaje?.id) {
        const chatId = this.activatedRoute.snapshot.queryParams['chatId'];
        this.editForm.patchValue({ fechaEnvio: dayjs().toISOString() });

        // 2. Si venimos de un chat (hilo), lo asignamos automáticamente
        if (chatId) {
          this.chatService.find(chatId).subscribe((res: any) => {
            // Pillamos el chat ya sea formato HttpResponse o directo
            const chatEncontrado = res.body ?? res;
            if (chatEncontrado) {
              this.editForm.patchValue({ chat: chatEncontrado });
            }
          });
        }

        // 3. El usuario logueado es el creador del mensaje
        this.accountService
          .identity()
          .pipe(take(1))
          .subscribe(account => {
            if (account) {
              this.userService.query({ 'login.equals': account.login }).subscribe(res => {
                if (res.body?.[0]) {
                  this.editForm.patchValue({ creador: res.body[0] });
                }
              });
            }
          });
      } else {
        this.updateForm(mensaje);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const mensaje = this.mensajeFormService.getMensaje(this.editForm);
    if (mensaje.id === null) {
      this.subscribeToSaveResponse(this.mensajeService.create(mensaje));
    } else {
      this.subscribeToSaveResponse(this.mensajeService.update(mensaje));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IMensaje | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Manejo de errores
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(mensaje: IMensaje): void {
    this.mensaje = mensaje;
    this.mensajeFormService.resetForm(this.editForm, mensaje);

    this.chatsSharedCollection.update(chats => this.chatService.addChatToCollectionIfMissing<IChat>(chats, mensaje.chat));
    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, mensaje.creador));
  }

  protected loadRelationshipsOptions(): void {
    this.chatService
      .query()
      .pipe(map((res: HttpResponse<IChat[]>) => res.body ?? []))
      .pipe(map((chats: IChat[]) => this.chatService.addChatToCollectionIfMissing<IChat>(chats, this.mensaje?.chat)))
      .subscribe((chats: IChat[]) => this.chatsSharedCollection.set(chats));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.mensaje?.creador)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
