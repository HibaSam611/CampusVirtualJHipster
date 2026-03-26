/* eslint-disable @typescript-eslint/member-ordering */
/* eslint-disable @angular-eslint/no-output-on-prefix */
import { HttpResponse, HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal, Input, Output, EventEmitter } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { DataUtils } from 'app/core/util/data-util.service';
import { EventManager } from 'app/core/util/event-manager.service';
import { EstadoEntrega } from 'app/entities/enumerations/estado-entrega.model';
import { ITarea } from 'app/entities/tarea/tarea.model';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IEntrega } from '../entrega.model';
import { EntregaService } from '../service/entrega.service';
import { EntregaFormGroup, EntregaFormService } from './entrega-form.service';
import { UserService } from 'app/entities/user/service/user.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { AccountService } from 'app/core/auth/account.service';

// --- NUEVAS IMPORTACIONES PARA TOASTS ---
import { AlertService } from 'app/core/util/alert.service';

@Component({
  selector: 'jhi-entrega-update',
  templateUrl: './entrega-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class EntregaUpdate implements OnInit {
  @Input() tareaDelCurso: ITarea | null = null;

  // -- DETALLE 2: Eventos para decirle al padre que se cierre --
  @Output() onSaved = new EventEmitter<void>();
  @Output() onCancel = new EventEmitter<void>();

  readonly isSaving = signal(false);
  readonly isUploading = signal(false);

  entrega: IEntrega | null = null;
  me: IUser | null = null;

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected entregaService = inject(EntregaService);
  protected entregaFormService = inject(EntregaFormService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly accountService = inject(AccountService);

  // -- DETALLE 2: Inyectamos el AlertService para Toasts --
  private readonly alertService = inject(AlertService);

  editForm: any = this.entregaFormService.createEntregaFormGroup();

  ngOnInit(): void {
    this.accountService.identity().subscribe(account => {
      if (account) {
        this.userService.query().subscribe((res: HttpResponse<IUser[]>) => {
          const users = res.body ?? [];
          const me = users.find(u => u.login === account.login);

          if (me) {
            this.me = me;
            // eslint-disable-next-line @typescript-eslint/no-explicit-any
            this.editForm.patchValue({
              alumno: me as any,
              tarea: this.tareaDelCurso as any,
              estado: EstadoEntrega.ENTREGADO,
              fechaEntrega: dayjs() as unknown as any,
            });
          }
        });
      }
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file: File = input.files[0];
      this.isUploading.set(true);

      const formData = new FormData();
      formData.append('file', file);

      const uploadUrl = this.applicationConfigService.getEndpointFor('api/entregas/upload');

      this.http.post<{ rutaArchivo: string }>(uploadUrl, formData).subscribe({
        next: response => {
          this.editForm.patchValue({ rutaArchivo: response.rutaArchivo });
          this.isUploading.set(false);
          // DETALLE 2: Usamos Toast de Éxito al subir
          this.alertService.addAlert({
            type: 'info',
            message: 'Archivo subido al servidor temporalmente. ¡No olvides darle a Entregar!',
            timeout: 5000,
          });
        },
        error: () => {
          this.isUploading.set(false);
          // DETALLE 2: Usamos Toast de Error
          this.alertService.addAlert({ type: 'danger', message: 'Hubo un error al subir el archivo. Inténtalo de nuevo.', timeout: 5000 });
        },
      });
    }
  }

  eliminarArchivo(): void {
    this.editForm.patchValue({ rutaArchivo: null });
  }

  // DETALLE 2: Función para cancelar y avisar al padre
  cancelarUpload(): void {
    this.editForm.reset();
    this.eliminarArchivo();
    this.onCancel.emit();
  }

  save(): void {
    this.isSaving.set(true);
    this.editForm.patchValue({ fechaEntrega: dayjs() as any });

    const entrega = this.entregaFormService.getEntrega(this.editForm);
    entrega.alumno = this.me as any;
    entrega.tarea = this.tareaDelCurso as any;
    if (entrega.id === null) {
      this.subscribeToSaveResponse(this.entregaService.create(entrega));
    } else {
      this.subscribeToSaveResponse(this.entregaService.update(entrega));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEntrega | null>): void {
    result.pipe(finalize(() => this.isSaving.set(false))).subscribe({
      next: () => {
        // DETALLE 2: Usamos Toast de Éxito Final
        this.alertService.addAlert({ type: 'success', message: '¡Enhorabuena! Tu tarea ha sido entregada correctamente.', timeout: 5000 });
        // Avisamos al padre para que se cierre
        this.onSaved.emit();
      },
      error: () => {
        // DETALLE 2: Usamos Toast de Error Final
        this.alertService.addAlert({
          type: 'danger',
          message: 'Ups, hubo un problema al guardar tu entrega en la base de datos.',
          timeout: 5000,
        });
      },
    });
  }
}
