/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable prettier/prettier */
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

@Component({
  selector: 'jhi-curso-detail',
  templateUrl: './curso-detail.html',
  styleUrl: './curso-detail.scss',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe],
})
export class CursoDetail {
  readonly curso = input<ICurso | null>(null);
  readonly temas = signal<ITema[]>([]);

  protected temaService = inject(TemaService);
  protected accountService = inject(AccountService);
  readonly isProfesorOrAdmin = this.accountService.hasAnyAuthority(['ROLE_PROFESOR', 'ROLE_ADMIN']);

  constructor() {
    effect(() => {
      const cursoActual = this.curso();

      if (!cursoActual?.id) {
        this.temas.set([]);
        return;
      }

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
}
