import { Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { DataUtils } from 'app/core/util/data-util.service';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { ITarea } from '../tarea.model';
import { AccountService } from 'app/core/auth/account.service';

@Component({
  selector: 'jhi-tarea-detail',
  templateUrl: './tarea-detail.html',
  styleUrl: './tarea-detail.scss', // <-- Añadimos los estilos
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatetimePipe],
})
export class TareaDetail {
  readonly tarea = input<ITarea | null>(null);

  // Variable para saber si mostramos los controles de edición
  isProfesorOrAdmin = false;

  protected dataUtils = inject(DataUtils);
  protected accountService = inject(AccountService);

  constructor() {
    // Comprobamos si es profesor para habilitar el modo edición
    this.accountService.identity().subscribe(account => {
      if (account) {
        this.isProfesorOrAdmin = this.accountService.hasAnyAuthority(['ROLE_ADMIN', 'ROLE_PROFESOR']);
      }
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  previousState(): void {
    globalThis.history.back();
  }
}
