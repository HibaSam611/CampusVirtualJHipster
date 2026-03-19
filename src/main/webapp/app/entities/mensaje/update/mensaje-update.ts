import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IChat } from 'app/entities/chat/chat.model';
import { ChatService } from 'app/entities/chat/service/chat.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IMensaje } from '../mensaje.model';
import { MensajeService } from '../service/mensaje.service';

import { MensajeFormGroup, MensajeFormService } from './mensaje-form.service';

@Component({
  selector: 'jhi-mensaje-update',
  templateUrl: './mensaje-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class MensajeUpdate implements OnInit {
  readonly isSaving = signal(false);
  mensaje: IMensaje | null = null;

  chatsSharedCollection = signal<IChat[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected mensajeService = inject(MensajeService);
  protected mensajeFormService = inject(MensajeFormService);
  protected chatService = inject(ChatService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: MensajeFormGroup = this.mensajeFormService.createMensajeFormGroup();

  compareChat = (o1: IChat | null, o2: IChat | null): boolean => this.chatService.compareChat(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ mensaje }) => {
      this.mensaje = mensaje;
      if (mensaje) {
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
    // Api for inheritance.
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
