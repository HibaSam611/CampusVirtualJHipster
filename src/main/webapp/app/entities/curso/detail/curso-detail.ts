/* eslint-disable @typescript-eslint/member-ordering */
import { Component, effect, inject, input, signal, computed } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { NgClass, UpperCasePipe } from '@angular/common';
import { ChatUpdate } from 'app/entities/chat/update/chat-update';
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
  faLock,
  faSearch,
  faEye,
  faBell,
  faBullhorn,
  faBellSlash,
} from '@fortawesome/free-solid-svg-icons';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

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
import { ConfirmDeleteDialog } from 'app/shared/delete-confirm/confirm-delete-dialog';
import { TemaUpdate } from 'app/entities/tema/update/tema-update';

@Component({
  selector: 'jhi-curso-detail',
  templateUrl: './curso-detail.html',
  styleUrl: './curso-detail.scss',
  standalone: true,
  imports: [
    FontAwesomeModule,
    Alert,
    AlertError,
    TranslateDirective,
    TranslateModule,
    RouterLink,
    FormatMediumDatetimePipe,
    UpperCasePipe,
    NgClass,
  ],
})
export class CursoDetail {
  readonly curso = input<ICurso | null>(null);
  readonly temas = signal<ITema[]>([]); // Lista bruta de todos los hilos que vienen del servidor
  readonly hilosBruto = signal<IChat[]>([]);

  readonly hilos = computed(() => this.hilosBruto().filter(h => !h.nombre?.trim().startsWith('[AVISO]')));
  readonly anuncios = computed(() => this.hilosBruto().filter(h => h.nombre?.trim().startsWith('[AVISO]')));

  // Control de interfaz
  readonly activeTab = signal<'FORO' | 'ANUNCIOS'>('FORO');
  isProfesorOrAdmin = false;
  readonly nivelAcceso = signal<'TOTAL' | 'LECTURA' | 'DENEGADO' | 'CARGANDO'>('CARGANDO');

  protected chatService = inject(ChatService);
  protected temaService = inject(TemaService);
  protected accountService = inject(AccountService);
  protected modalService = inject(NgbModal);
  protected cursoService = inject(CursoService);
  protected library = inject(FaIconLibrary);
  protected router = inject(Router);
  protected translateService = inject(TranslateService);

  constructor() {
    this.library.addIcons(
      faComments,
      faCommentDots,
      faChevronRight,
      faGhost,
      faPlus,
      faHome,
      faBook,
      faUsers,
      faTrashAlt,
      faLock,
      faSearch,
      faEye,
      faBell,
      faBullhorn,
      faBellSlash,
    );

    effect(() => {
      const cursoActual = this.curso();

      if (!cursoActual?.id) {
        this.temas.set([]);
        this.hilosBruto.set([]);
        this.nivelAcceso.set('DENEGADO');
        return;
      }

      this.accountService.identity().subscribe(account => {
        if (account) {
          const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
          const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);

          if (isAdmin) {
            this.nivelAcceso.set('TOTAL');
            this.isProfesorOrAdmin = true;
          } else if (isProfe) {
            if (cursoActual.profesor?.login === account.login) {
              this.nivelAcceso.set('TOTAL');
              this.isProfesorOrAdmin = true;
            } else {
              this.nivelAcceso.set('LECTURA');
              this.isProfesorOrAdmin = false;
            }
          } else {
            this.isProfesorOrAdmin = false;
            const matriculado = cursoActual.alumnoses?.some(a => a.login === account.login) ?? false;
            this.nivelAcceso.set(matriculado ? 'TOTAL' : 'DENEGADO');
          }

          if (this.nivelAcceso() !== 'DENEGADO') {
            this.loadTemas(cursoActual.id);
            this.loadForo(cursoActual.id);

            if (isProfe) {
              this.guardarCursoReciente(cursoActual.id, 'recent_courses_profe');
            } else if (!isAdmin) {
              this.guardarCursoReciente(cursoActual.id, 'recent_courses_alumno');
            }
          }
        }
      });
    });
  }

  private guardarCursoReciente(cursoId: number, key: string): void {
    let recents: number[] = JSON.parse(localStorage.getItem(key) || '[]');
    recents = recents.filter(id => id !== cursoId);
    recents.unshift(cursoId);
    recents = recents.slice(0, 3);
    localStorage.setItem(key, JSON.stringify(recents));
  }
  borrarTema(id: number): void {
    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('entity.delete.title');
    modalRef.componentInstance.message = '¿Estás seguro de que deseas eliminar este tema?';
    modalRef.componentInstance.warning = this.translateService.instant('curso.detail.deleteWarning.tema');
    modalRef.closed.subscribe(() => {
      this.temaService.delete(id).subscribe(() => {
        this.temas.update(temasActuales => temasActuales.filter(t => t.id !== id));
      });
    });
  }

  openNuevoTemaModal(): void {
    const modalRef = this.modalService.open(TemaUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.cursoId = this.curso()?.id;
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') globalThis.location.reload();
    });
  }

  openNuevoChatModal(isAviso = false): void {
    const modalRef = this.modalService.open(ChatUpdate, { size: 'lg', backdrop: 'static', centered: true });

    // Pasamos los datos necesarios al componente del modal
    modalRef.componentInstance.cursoIdProp = this.curso()?.id;
    modalRef.componentInstance.isAvisoProp = isAviso;

    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') {
        const id = this.curso()?.id;
        if (id) this.loadForo(id); // Recargamos la lista sin refrescar la página
      }
    });
  }

  loadTemas(cursoId: number): void {
    this.temaService.query({ 'cursoId.equals': cursoId, sort: ['orden,asc'], size: 100 }).subscribe({
      next: res => {
        const temasOrdenados = (res.body ?? []).sort((a, b) => (a.orden ?? 0) - (b.orden ?? 0));
        this.temas.set(temasOrdenados);
      },
      error: () => this.temas.set([]),
    });
  }

  loadForo(cursoId: number): void {
    this.chatService.query({ 'cursoId.equals': cursoId }).subscribe({
      next: res => {
        const soloHilosDeEsteCurso = (res.body ?? []).filter(h => h.curso?.id === cursoId);
        this.hilosBruto.set(soloHilosDeEsteCurso);
      },
      error: () => this.hilosBruto.set([]),
    });
  }

  borrarForo(id: number): void {
    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('curso.detail.foro.deleteTitle');
    modalRef.componentInstance.message = this.translateService.instant('curso.detail.foro.deleteConfirm');
    modalRef.componentInstance.warning = this.translateService.instant('curso.detail.foro.deleteWarning');
    modalRef.closed.subscribe(() => {
      this.chatService.delete(id).subscribe({
        next: () => {
          const currentCurso = this.curso();
          if (currentCurso?.id) {
            this.loadForo(currentCurso.id);
          }
        },
        error: () => {
          const errorMessage = this.translateService.instant('curso.detail.foro.deleteError');
          alert(errorMessage);
        },
      });
    });
  }

  borrarAnuncio(id: number): void {
    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('curso.detail.anuncios.delete');
    modalRef.componentInstance.message = this.translateService.instant('curso.detail.anuncios.deleteConfirm');
    modalRef.componentInstance.warning = this.translateService.instant('curso.detail.anuncios.deleteWarning');
    modalRef.closed.subscribe(() => {
      this.chatService.delete(id).subscribe({
        next: () => {
          const currentCurso = this.curso();
          if (currentCurso?.id) {
            this.loadForo(currentCurso.id);
          }
        },
        error: () => {
          const errorMessage = this.translateService.instant('curso.detail.anuncios.deleteError');
          alert(errorMessage);
        },
      });
    });
  }

  irAMatriculacion(): void {
    this.router.navigate(['/cursos/otros-cursos']);
  }

  openEditarCursoModal(cursoAEditar: ICurso): void {
    const modalRef = this.modalService.open(CursoUpdate, { size: 'lg', backdrop: 'static', centered: true });
    modalRef.componentInstance.curso = cursoAEditar;
    modalRef.closed.subscribe(reason => {
      if (reason === 'saved') globalThis.location.reload();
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
    if (!currentCurso?.id || !alumnoToRemove.id) return;

    const modalRef = this.modalService.open(ConfirmDeleteDialog, { centered: true, backdrop: 'static' });
    modalRef.componentInstance.title = this.translateService.instant('curso.detail.alumnosModal.expulsarTitle');
    modalRef.componentInstance.message = this.translateService.instant('curso.detail.alumnosModal.expulsarConfirm', {
      username: alumnoToRemove.login,
    });
    modalRef.componentInstance.warning = this.translateService.instant('curso.detail.alumnosModal.expulsarWarning');
    modalRef.closed.subscribe(() => {
      this.cursoService.expulsarAlumno(currentCurso.id, alumnoToRemove.id).subscribe({
        next() {
          globalThis.location.reload();
        },
        error: () => {
          const errorMessage = this.translateService.instant('curso.detail.alumnosModal.expulsarError');
          alert(errorMessage);
        },
      });
    });
  }
}
