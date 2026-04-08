import { Component, effect, inject, input, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule, FaIconLibrary } from '@fortawesome/angular-fontawesome';
import {
  faComments,
  faCommentDots,
  faChevronRight,
  faGhost,
  faPlus,
  faHome,
  faBook,
  faUsers,
  faTrashAlt,
} from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';

import { TemaService } from 'app/entities/tema/service/tema.service';
import { ITema } from 'app/entities/tema/tema.model';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { ICurso } from '../curso.model';
import { AccountService } from 'app/core/auth/account.service';

import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { CursoService } from '../service/curso.service';
import { IUser } from 'app/entities/user/user.model';

import { ChatService } from 'app/entities/chat/service/chat.service';
import { IChat } from 'app/entities/chat/chat.model';

import { CursoUpdate } from '../update/curso-update';
import { UpperCasePipe } from '@angular/common';

@Component({
  selector: 'jhi-curso-detail',
  templateUrl: './curso-detail.html',
  styleUrl: './curso-detail.scss',
  standalone: true,
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe, UpperCasePipe],
})
export class CursoDetail {
  readonly curso = input<ICurso | null>(null);
  readonly temas = signal<ITema[]>([]);
  readonly hilos = signal<IChat[]>([]); // Señal para los debates del foro

  isProfesorOrAdmin = false;

  protected chatService = inject(ChatService);
  protected temaService = inject(TemaService);
  protected accountService = inject(AccountService);
  protected modalService = inject(NgbModal);
  protected cursoService = inject(CursoService);
  protected library = inject(FaIconLibrary);

  constructor() {
    // Registramos los iconos necesarios para el foro y la vista
    this.library.addIcons(faComments, faCommentDots, faChevronRight, faGhost, faPlus, faHome, faBook, faUsers, faTrashAlt);

    effect(() => {
      const cursoActual = this.curso();

      if (!cursoActual?.id) {
        this.temas.set([]);
        this.hilos.set([]);
        return;
      }

      // 1. Verificar permisos
      this.accountService.identity().subscribe(account => {
        if (account) {
          const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
          const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);
          this.isProfesorOrAdmin = isAdmin || (isProfe && cursoActual.profesor?.login === account.login);
        }
      });

      // 2. Cargar Temas del curso
      this.temaService
        .query({
          'cursoId.equals': cursoActual.id,
          sort: ['orden,asc'],
          size: 100,
        })
        .subscribe({
          next: res => {
            const temasOrdenados = (res.body ?? []).sort((a, b) => (a.orden ?? 0) - (b.orden ?? 0));
            this.temas.set(temasOrdenados);
          },
          error: () => this.temas.set([]),
        });

      // 3. Cargar Hilos del Foro (Chats) automáticamente
      this.loadForo(cursoActual.id);
    });
  }

  loadForo(cursoId: number): void {
    // Filtramos los chats que pertenecen a este curso
    this.chatService.query({ 'cursoId.equals': cursoId }).subscribe({
      next: res => this.hilos.set(res.body ?? []),
      error: () => this.hilos.set([]),
    });
  }

  openEditarCursoModal(cursoAEditar: ICurso): void {
    const modalRef = this.modalService.open(CursoUpdate, {
      size: 'lg',
      backdrop: 'static',
      centered: true,
    });

    modalRef.componentInstance.curso = cursoAEditar;

    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        globalThis.location.reload();
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  openAlumnosModal(content: any): void {
    this.modalService.open(content, { size: 'md', centered: true, scrollable: true });
  }

  expulsarAlumno(alumnoToRemove: IUser): void {
    const currentCurso = this.curso();
    if (!currentCurso) return;

    if (confirm(`¿Estás seguro de que quieres expulsar a ${alumnoToRemove.login} del curso?`)) {
      const updatedAlumnos = currentCurso.alumnoses?.filter(a => a.id !== alumnoToRemove.id) ?? [];
      const updatedCurso = { ...currentCurso, alumnoses: updatedAlumnos };

      this.cursoService.update(updatedCurso).subscribe({
        next() {
          // Recarga suave: En lugar de reload total, podrías actualizar la señal si JHipster lo permite
          globalThis.location.reload();
        },
        error() {
          alert('Error al expulsar al alumno. Inténtalo de nuevo.');
        },
      });
    }
  }
}
