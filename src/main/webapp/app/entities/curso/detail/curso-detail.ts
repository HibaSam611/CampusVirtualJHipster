import { Component, effect, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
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

@Component({
  selector: 'jhi-curso-detail',
  templateUrl: './curso-detail.html',
  styleUrl: './curso-detail.scss',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe],
})
export class CursoDetail {
  readonly curso = input<ICurso | null>(null);
  readonly temas = signal<ITema[]>([]);

  isProfesorOrAdmin = false;

  protected temaService = inject(TemaService);
  protected accountService = inject(AccountService);
  protected modalService = inject(NgbModal);
  protected cursoService = inject(CursoService);

  constructor() {
    effect(() => {
      const cursoActual = this.curso();

      if (!cursoActual?.id) {
        this.temas.set([]);
        return;
      }

      this.accountService.identity().subscribe(account => {
        if (account) {
          const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
          const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);

          this.isProfesorOrAdmin = isAdmin || (isProfe && cursoActual.profesor?.login === account.login);
        }
      });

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
          error: () => {
            this.temas.set([]);
          },
        });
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
      const updatedAlumnos = currentCurso.alumnoses?.filter(a => a.id !== alumnoToRemove.id) || [];
      const updatedCurso = { ...currentCurso, alumnoses: updatedAlumnos };

      this.cursoService.update(updatedCurso).subscribe({
        next: () => {
          window.location.reload();
        },
        error: () => {
          alert('Error al expulsar al alumno. Inténtalo de nuevo.');
        },
      });
    }
  }
}
