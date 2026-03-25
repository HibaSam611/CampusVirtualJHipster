import { Component, effect, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpResponse } from '@angular/common/http';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITema } from '../tema.model';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { TareaService } from 'app/entities/tarea/service/tarea.service';
import { AccountService } from 'app/core/auth/account.service';
import { CursoService } from 'app/entities/curso/service/curso.service'; // <-- Añadimos el servicio de Curso

@Component({
  selector: 'jhi-tema-detail',
  templateUrl: './tema-detail.html',
  styleUrl: './tema-detail.scss',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe],
})
export class TemaDetail {
  readonly tema = input<ITema | null>(null);

  tareas = signal<ITarea[]>([]);
  isProfesorOrAdmin = false;

  protected tareaService = inject(TareaService);
  protected accountService = inject(AccountService);
  protected cursoService = inject(CursoService); // <-- Lo inyectamos aquí

  constructor() {
    effect(() => {
      const temaActual = this.tema();
      if (temaActual?.id) {
        this.loadTareas(temaActual.id);

        // 🚨 SOLUCIÓN: Pedimos el curso completo usando el ID para poder ver quién es su profesor
        if (temaActual.curso?.id) {
          this.cursoService.find(temaActual.curso.id).subscribe({
            next: cursoCompleto => {
              this.accountService.identity().subscribe(account => {
                if (account) {
                  const isAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
                  const isProfe = this.accountService.hasAnyAuthority(['ROLE_PROFESOR']);

                  // Ahora sí podemos comparar con el profesor del curso completo
                  this.isProfesorOrAdmin = isAdmin || (isProfe && cursoCompleto?.profesor?.login === account.login);
                }
              });
            },
          });
        } else {
          this.accountService.identity().subscribe(account => {
            if (account) this.isProfesorOrAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN']);
          });
        }
      }
    });
  }

  loadTareas(temaId: number): void {
    this.tareaService.query({ 'temaId.equals': temaId }).subscribe({
      next: (res: HttpResponse<ITarea[]>) => {
        this.tareas.set(res.body ?? []);
      },
    });
  }

  delete(tarea: ITarea): void {
    if (confirm(`¿Estás seguro de que quieres eliminar la tarea "${tarea.titulo}"?`)) {
      this.tareaService.delete(tarea.id).subscribe({
        next: () => {
          const temaActual = this.tema();
          if (temaActual?.id) {
            this.loadTareas(temaActual.id);
          }
        },
        error: () => {
          alert('Hubo un error al intentar eliminar la tarea.');
        },
      });
    }
  }

  previousState(): void {
    globalThis.history.back();
  }
}
