/* eslint-disable @typescript-eslint/no-empty-function */
import { HttpResponse, HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormControl } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { FontAwesomeModule, FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faComments, faUser, faChevronRight, faBan, faSave, faBullhorn, faSearch } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, of } from 'rxjs';
import { finalize, map, switchMap, take, debounceTime, distinctUntilChanged } from 'rxjs/operators';

import { ICurso } from 'app/entities/curso/curso.model';
import { CursoService } from 'app/entities/curso/service/curso.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IChat } from '../chat.model';
import { ChatService } from '../service/chat.service';
import { AccountService } from 'app/core/auth/account.service';
import { NgClass } from '@angular/common';

import { ChatFormGroup, ChatFormService } from './chat-form.service';
import dayjs from 'dayjs/esm';

@Component({
  selector: 'jhi-chat-update',
  templateUrl: './chat-update.html',
  standalone: true,
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgClass],
})
export class ChatUpdate implements OnInit {
  readonly isSaving = signal(false);
  readonly esModoPrivado = signal(false);
  readonly isAviso = signal(false);

  // 🔍 Variables para el buscador reactivo al Backend
  searchQuery = new FormControl('');
  filteredUsers = signal<IUser[]>([]);

  chat: IChat | null = null;
  editForm!: ChatFormGroup;
  cursosSharedCollection = signal<ICurso[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected chatService = inject(ChatService);
  protected chatFormService = inject(ChatFormService);
  protected cursoService = inject(CursoService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  protected accountService = inject(AccountService);
  protected router = inject(Router);
  protected library = inject(FaIconLibrary);
  protected http = inject(HttpClient); // Inyectamos HttpClient para llamar al nuevo endpoint

  compareCurso = (o1: ICurso | null, o2: ICurso | null): boolean => this.cursoService.compareCurso(o1, o2);
  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  constructor() {
    this.library.addIcons(faComments, faUser, faChevronRight, faBan, faSave, faBullhorn, faSearch);
  }

  ngOnInit(): void {
    this.editForm = this.chatFormService.createChatFormGroup();

    this.activatedRoute.data.subscribe(({ chat }) => {
      this.chat = chat;

      this.activatedRoute.queryParams.subscribe(params => {
        const cursoId = params['cursoId'];
        const esAnuncio = params['isAviso'] === 'true' || params['esAviso'] === 'true';

        if (!chat?.id && !cursoId) {
          this.esModoPrivado.set(true);
          this.loadRelationshipsOptions();
          this.setupBuscador();
          return;
        }

        if (chat?.id == null) {
          this.editForm.patchValue({ fechaCreacion: dayjs().toISOString() as any });

          if (esAnuncio) {
            this.isAviso.set(true);
            this.editForm.patchValue({ nombre: '[AVISO] ' });
          }

          if (cursoId) {
            this.cursoService.find(cursoId).subscribe((res: any) => {
              const cursoEncontrado = res.body ?? res;
              this.editForm.patchValue({ curso: cursoEncontrado });
            });
          }

          this.accountService
            .identity()
            .pipe(
              take(1),
              switchMap(account => {
                if (!account?.login) return of(null);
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
    });
  }

  // 📡 Configuración del buscador reactivo contra el BACKEND
  setupBuscador(): void {
    this.searchQuery.valueChanges
      .pipe(
        debounceTime(300), // Espera 300ms para no saturar la base de datos
        distinctUntilChanged(),
      )
      .subscribe(query => {
        this.ejecutarBusqueda(query || '');
      });
  }

  ejecutarBusqueda(query: string): void {
    // 🔥 Llamamos al nuevo endpoint que creamos en Spring Boot
    this.http
      .get<IUser[]>('/api/chats/available-users', {
        params: {
          query: query,
          size: '15', // Traemos solo los 15 primeros resultados por rendimiento
        },
      })
      .subscribe(users => {
        this.filteredUsers.set(users);
      });
  }

  getRoleDisplay(user: any): string {
    if (!user.authorities) return 'Alumno';
    if (user.authorities.includes('ROLE_ADMIN')) return 'Administrador';
    if (user.authorities.includes('ROLE_PROFESOR')) return 'Profesor';
    return 'Alumno';
  }

  save(): void {
    this.isSaving.set(true);
    const chat = this.chatFormService.getChat(this.editForm);

    if (this.isAviso() && chat.nombre && !chat.nombre.startsWith('[AVISO]')) {
      chat.nombre = `[AVISO] ${chat.nombre}`;
    }

    if (chat.id === null) {
      this.subscribeToSaveResponse(this.chatService.create(chat));
    } else {
      this.subscribeToSaveResponse(this.chatService.update(chat));
    }
  }

  iniciarChatPrivado(usuarioDestino: IUser): void {
    if (!usuarioDestino.login) return;
    this.isSaving.set(true);
    this.chatService.getOrCreatePrivateChat(usuarioDestino.login).subscribe({
      next: chatCreado => this.router.navigate(['/chat', chatCreado.id, 'view']),
      error: () => this.isSaving.set(false),
    });
  }

  protected subscribeToSaveResponse(result: Observable<IChat | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.isSaving.set(false),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {}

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
      .subscribe(cursos => this.cursosSharedCollection.set(cursos));

    if (this.esModoPrivado()) {
      // Lanzamos la primera búsqueda vacía directamente al backend
      this.ejecutarBusqueda('');
    } else {
      this.userService.query().subscribe(res => this.usersSharedCollection.set(res.body ?? []));
    }
  }

  previousState(): void {
    globalThis.history.back();
  }
}
