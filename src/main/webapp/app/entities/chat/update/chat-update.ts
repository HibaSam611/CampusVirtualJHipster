import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, of } from 'rxjs';
import { finalize, map, switchMap, take } from 'rxjs/operators';

import { ICurso } from 'app/entities/curso/curso.model';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IChat } from '../chat.model';
import { ChatService } from '../service/chat.service';
import { AccountService } from 'app/core/auth/account.service'; // <-- Importante para el autor

import { ChatFormGroup, ChatFormService } from './chat-form.service';
import dayjs from 'dayjs/esm';

@Component({
  selector: 'jhi-chat-update',
  templateUrl: './chat-update.html',
  standalone: true,
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ChatUpdate implements OnInit {
  readonly isSaving = signal(false);
  chat: IChat | null = null;

  editForm!: ChatFormGroup;
  cursosSharedCollection = signal<ICurso[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected chatService = inject(ChatService);
  protected chatFormService = inject(ChatFormService);

  protected cursoService = inject(CursoService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  protected accountService = inject(AccountService); // <-- Inyectamos el servicio de cuenta

  compareCurso = (o1: ICurso | null, o2: ICurso | null): boolean => this.cursoService.compareCurso(o1, o2);
  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.editForm = this.chatFormService.createChatFormGroup();
    this.activatedRoute.data.subscribe(({ chat }) => {
      this.chat = chat;

      if (chat?.id == null) {
        // 1. Fecha actual
        this.editForm.patchValue({ fechaCreacion: dayjs().toISOString() as any });

        // 2. Asignar Curso desde la URL
        const cursoId = this.activatedRoute.snapshot.queryParams['cursoId'];
        if (cursoId) {
          this.cursoService.find(cursoId).subscribe((res: any) => {
            const cursoEncontrado = res.body ?? res;
            this.editForm.patchValue({ curso: cursoEncontrado });
          });
        }
        // 3. Asignar el creador del debate (usuario actual)
        this.accountService
          .identity()
          .pipe(
            take(1),
            switchMap(account => {
              if (!account?.login) {
                return of(null);
              }
              return this.userService
                .query({ 'login.equals': account.login })
                .pipe(map((res: HttpResponse<IUser[]>) => ((res.body ?? []).length > 0 ? res.body![0] : null)));
            }),
          )
          .subscribe((autorReal: IUser | null) => {
            if (autorReal) {
              this.editForm.patchValue({ admin: autorReal });
              this.usersSharedCollection.update(list => this.userService.addUserToCollectionIfMissing<IUser>(list, autorReal));
            }
            this.loadRelationshipsOptions();
          });
      } else {
        this.updateForm(chat);
        this.loadRelationshipsOptions();
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const chat = this.chatFormService.getChat(this.editForm);
    if (chat.id === null) {
      this.subscribeToSaveResponse(this.chatService.create(chat));
    } else {
      this.subscribeToSaveResponse(this.chatService.update(chat));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IChat | null>): void {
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

  protected updateForm(chat: IChat): void {
    this.chat = chat;
    this.chatFormService.resetForm(this.editForm, chat);

    this.cursosSharedCollection.update(cursos => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, chat.curso));
    this.usersSharedCollection.update(users =>
      this.userService.addUserToCollectionIfMissing<IUser>(users, chat.admin, ...(chat.usuarioses ?? [])),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.cursoService
      .query()
      .pipe(map((res: HttpResponse<ICurso[]>) => res.body ?? []))
      .pipe(map((cursos: ICurso[]) => this.cursoService.addCursoToCollectionIfMissing<ICurso>(cursos, this.chat?.curso)))
      .subscribe((cursos: ICurso[]) => this.cursosSharedCollection.set(cursos));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(
        map((users: IUser[]) =>
          this.userService.addUserToCollectionIfMissing<IUser>(users, this.chat?.admin, ...(this.chat?.usuarioses ?? [])),
        ),
      )
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
